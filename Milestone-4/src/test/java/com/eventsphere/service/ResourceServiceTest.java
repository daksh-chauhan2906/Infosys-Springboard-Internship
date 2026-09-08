package com.eventsphere.service;

import com.eventsphere.model.Event;
import com.eventsphere.model.Resource;
import com.eventsphere.model.ResourceAllocation;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.ResourceAllocationRepository;
import com.eventsphere.repository.ResourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private ResourceAllocationRepository resourceAllocationRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private ResourceService resourceService;

    // -------------------------------------------------------
    // allocate()
    // -------------------------------------------------------

    @Test
    void allocate_reducesAvailableQuantity() {
        Event event = new Event();
        event.setId(1L);
        event.setStartDateTime(LocalDateTime.of(2027, 5, 1, 10, 0));
        event.setEndDateTime(LocalDateTime.of(2027, 5, 1, 12, 0));

        Resource resource = new Resource();
        resource.setId(2L);
        resource.setTotalQuantity(50);
        resource.setAvailableQuantity(50);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(resourceRepository.findById(2L)).thenReturn(Optional.of(resource));
        // no other events are using this resource in the same window
        when(resourceAllocationRepository.sumOverlappingQuantity(
                eq(2L), eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0);
        when(resourceRepository.save(any(Resource.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resourceAllocationRepository.save(any(ResourceAllocation.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        resourceService.allocate(1L, 2L, 10);

        assertEquals(40, resource.getAvailableQuantity());
    }

    @Test
    void allocate_whenInsufficientQuantityInWindow_throwsException() {
        Event event = new Event();
        event.setId(1L);
        event.setStartDateTime(LocalDateTime.of(2027, 5, 1, 10, 0));
        event.setEndDateTime(LocalDateTime.of(2027, 5, 1, 12, 0));

        Resource resource = new Resource();
        resource.setId(2L);
        resource.setTotalQuantity(5);
        resource.setAvailableQuantity(5);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(resourceRepository.findById(2L)).thenReturn(Optional.of(resource));
        // all 5 units are already booked by another overlapping event
        when(resourceAllocationRepository.sumOverlappingQuantity(
                eq(2L), eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(5);

        // requesting 10 but only totalQuantity(5) - alreadyBooked(5) = 0 available
        assertThrows(IllegalArgumentException.class, () -> resourceService.allocate(1L, 2L, 10));
    }

    @Test
    void allocate_whenEventHasNoDateTimes_throwsException() {
        Event event = new Event();
        event.setId(1L);
        // startDateTime and endDateTime are null

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        assertThrows(IllegalStateException.class, () -> resourceService.allocate(1L, 2L, 5));
    }

    // -------------------------------------------------------
    // deallocate()
    // -------------------------------------------------------

    @Test
    void deallocate_restoresAvailableQuantity() {
        Resource resource = new Resource();
        resource.setId(2L);
        resource.setTotalQuantity(50);
        resource.setAvailableQuantity(40);

        ResourceAllocation allocation = new ResourceAllocation();
        allocation.setId(99L);
        allocation.setResource(resource);
        allocation.setQuantity(10);

        when(resourceAllocationRepository.findById(99L)).thenReturn(Optional.of(allocation));
        when(resourceRepository.save(any(Resource.class))).thenAnswer(inv -> inv.getArgument(0));

        resourceService.deallocate(99L);

        assertEquals(50, resource.getAvailableQuantity());
        verify(resourceAllocationRepository).deleteById(99L);
    }
}
