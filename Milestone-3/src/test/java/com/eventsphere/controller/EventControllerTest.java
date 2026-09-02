package com.eventsphere.controller;

import com.eventsphere.model.EventStatus;
import com.eventsphere.service.EventService;
import com.eventsphere.service.ResourceService;
import com.eventsphere.service.VenueService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @MockBean
    private VenueService venueService;

    @MockBean
    private ResourceService resourceService;

    @Test
    void createEvent_withBlankName_showsValidationError() throws Exception {
        when(venueService.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/events")
                        .param("name", "")
                        .param("date", "2027-01-15")
                        .param("time", "10:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("events/form"))
                .andExpect(model().attributeHasFieldErrors("event", "name"));
    }
}
