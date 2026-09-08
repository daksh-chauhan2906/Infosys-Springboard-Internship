package com.eventsphere.service;

import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.model.Event;
import com.eventsphere.model.Resource;
import com.eventsphere.model.ResourceAllocation;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final ResourceAllocationRepository resourceAllocationRepository;
    private final EventRepository eventRepository;

    public ResourceService(ResourceRepository resourceRepository,
                           ResourceAllocationRepository resourceAllocationRepository,
                           EventRepository eventRepository) {
        this.resourceRepository = resourceRepository;
        this.resourceAllocationRepository = resourceAllocationRepository;
        this.eventRepository = eventRepository;
    }

    public List<Resource> findAll() { return resourceRepository.findAll(); }

    public Resource findById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
    }

    @Transactional
    public Resource save(Resource resource) {
        resource.setAvailableQuantity(resource.getTotalQuantity());
        return resourceRepository.save(resource);
    }

    @Transactional
    public Resource update(Long id, Resource form) {
        Resource existing = findById(id);
        int allocatedQty = resourceAllocationRepository.sumAllocatedQuantityByResourceId(id);
        if (form.getTotalQuantity() < allocatedQty) {
            throw new IllegalArgumentException(
                    "Cannot reduce total quantity below the already-allocated amount (" + allocatedQty + ").");
        }
        existing.setName(form.getName());
        existing.setTotalQuantity(form.getTotalQuantity());
        existing.setAvailableQuantity(form.getTotalQuantity() - allocatedQty);
        return resourceRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        resourceAllocationRepository.deleteAllByResourceId(id);
        resourceRepository.deleteById(id);
    }

    /**
     * Allocate resource to event with optional setup/teardown buffer.
     * Effective booking window = [eventStart - bufferBefore, eventEnd + bufferAfter].
     * Checks how many units are already committed by OTHER events in the same window.
     */
    @Transactional
    public ResourceAllocation allocate(Long eventId, Long resourceId, int quantity,
                                       int bufferBeforeMinutes, int bufferAfterMinutes) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.getStartDateTime() == null || event.getEndDateTime() == null) {
            throw new IllegalStateException(
                    "Event must have start and end date/time before allocating resources.");
        }

        Resource resource = findById(resourceId);

        LocalDateTime effectiveStart = event.getStartDateTime().minusMinutes(bufferBeforeMinutes);
        LocalDateTime effectiveEnd   = event.getEndDateTime().plusMinutes(bufferAfterMinutes);

        int alreadyBooked = resourceAllocationRepository.sumOverlappingQuantity(
                resourceId, eventId, effectiveStart, effectiveEnd);

        int availableInWindow = resource.getTotalQuantity() - alreadyBooked;

        if (quantity > availableInWindow) {
            throw new IllegalArgumentException(
                    "Only " + availableInWindow + " unit(s) of '" + resource.getName() +
                    "' available in the requested time window" +
                    (bufferBeforeMinutes > 0 || bufferAfterMinutes > 0
                            ? " (including " + bufferBeforeMinutes + " min before + " +
                              bufferAfterMinutes + " min after buffer)" : "") +
                    ". Requested: " + quantity + ".");
        }

        ResourceAllocation allocation = new ResourceAllocation();
        allocation.setEvent(event);
        allocation.setResource(resource);
        allocation.setQuantity(quantity);
        allocation.setEffectiveStart(effectiveStart);
        allocation.setEffectiveEnd(effectiveEnd);
        allocation.setBufferBeforeMinutes(bufferBeforeMinutes);
        allocation.setBufferAfterMinutes(bufferAfterMinutes);

        resource.setAvailableQuantity(resource.getAvailableQuantity() - quantity);
        resourceRepository.save(resource);

        return resourceAllocationRepository.save(allocation);
    }

    /** Overload with no buffer. */
    @Transactional
    public ResourceAllocation allocate(Long eventId, Long resourceId, int quantity) {
        return allocate(eventId, resourceId, quantity, 0, 0);
    }

    @Transactional
    public void deallocate(Long allocationId) {
        ResourceAllocation allocation = resourceAllocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Allocation not found with id: " + allocationId));
        Resource resource = allocation.getResource();
        resource.setAvailableQuantity(resource.getAvailableQuantity() + allocation.getQuantity());
        resourceRepository.save(resource);
        resourceAllocationRepository.deleteById(allocationId);
    }
}
