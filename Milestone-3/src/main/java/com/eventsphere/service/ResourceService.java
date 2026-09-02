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

    public List<Resource> findAll() {
        return resourceRepository.findAll();
    }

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
        findById(id); // ensure it exists
        resourceAllocationRepository.deleteAllByResourceId(id);
        resourceRepository.deleteById(id);
    }

    @Transactional
    public ResourceAllocation allocate(Long eventId, Long resourceId, int quantity) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));
        Resource resource = findById(resourceId);
        if (quantity > resource.getAvailableQuantity()) {
            throw new IllegalArgumentException(
                    "Requested quantity (" + quantity + ") exceeds available quantity (" +
                    resource.getAvailableQuantity() + ").");
        }
        resource.setAvailableQuantity(resource.getAvailableQuantity() - quantity);
        resourceRepository.save(resource);

        ResourceAllocation allocation = new ResourceAllocation();
        allocation.setEvent(event);
        allocation.setResource(resource);
        allocation.setQuantity(quantity);
        return resourceAllocationRepository.save(allocation);
    }

    @Transactional
    public void deallocate(Long allocationId) {
        ResourceAllocation allocation = resourceAllocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found with id: " + allocationId));
        Resource resource = allocation.getResource();
        resource.setAvailableQuantity(resource.getAvailableQuantity() + allocation.getQuantity());
        resourceRepository.save(resource);
        resourceAllocationRepository.deleteById(allocationId);
    }
}
