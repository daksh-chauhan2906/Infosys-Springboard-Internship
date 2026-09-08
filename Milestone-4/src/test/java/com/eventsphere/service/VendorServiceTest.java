package com.eventsphere.service;

import com.eventsphere.model.Event;
import com.eventsphere.model.Vendor;
import com.eventsphere.model.VendorAssignment;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.VendorAssignmentRepository;
import com.eventsphere.repository.VendorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VendorServiceTest {

    @Mock
    private VendorRepository vendorRepository;

    @Mock
    private VendorAssignmentRepository vendorAssignmentRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private VendorService vendorService;

    @Test
    void assignVendor_duplicateAssignment_throwsException() {
        when(vendorAssignmentRepository.existsByEventIdAndVendorId(1L, 2L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> vendorService.assignVendor(1L, 2L));
    }

    @Test
    void assignVendor_success_savesAssignment() {
        Event event = new Event();
        event.setId(1L);
        event.setName("Test Event");

        Vendor vendor = new Vendor();
        vendor.setId(2L);
        vendor.setName("Catering Co");

        when(vendorAssignmentRepository.existsByEventIdAndVendorId(1L, 2L)).thenReturn(false);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(vendorRepository.findById(2L)).thenReturn(Optional.of(vendor));
        when(vendorAssignmentRepository.save(any(VendorAssignment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(notificationService.create(anyString(), any(), anyString())).thenReturn(null);

        VendorAssignment result = vendorService.assignVendor(1L, 2L);

        // Should not throw and should return a saved assignment
        assert result != null;
    }
}
