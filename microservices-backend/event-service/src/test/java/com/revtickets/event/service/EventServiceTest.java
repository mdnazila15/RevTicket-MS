package com.revtickets.event.service;

import com.revtickets.event.model.Event;
import com.revtickets.event.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event event;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setId(1L);
        event.setTitle("Test Event");
        event.setCategory("MOVIE");
        event.setDescription("Test Description");
        event.setCity("Test City");
        event.setPrice(100.0);
        event.setIsActive(true);
    }

    @Test
    void getAllEvents_Success() {
        // Given
        List<Event> events = Arrays.asList(event);
        when(eventRepository.findByIsActiveTrue()).thenReturn(events);

        // When
        List<Event> result = eventService.getAllEvents();

        // Then
        assertEquals(1, result.size());
        assertEquals(event, result.get(0));
        verify(eventRepository).findByIsActiveTrue();
    }

    @Test
    void getEventsByCategory_Success() {
        // Given
        List<Event> events = Arrays.asList(event);
        when(eventRepository.findByCategoryAndIsActiveTrue("MOVIE")).thenReturn(events);

        // When
        List<Event> result = eventService.getEventsByCategory("MOVIE");

        // Then
        assertEquals(1, result.size());
        assertEquals(event, result.get(0));
        verify(eventRepository).findByCategoryAndIsActiveTrue("MOVIE");
    }

    @Test
    void getEventById_Success() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // When
        Event result = eventService.getEventById(1L);

        // Then
        assertEquals(event, result);
        verify(eventRepository).findById(1L);
    }

    @Test
    void getEventById_NotFound() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> eventService.getEventById(1L));
        assertEquals("Event not found", exception.getMessage());
    }

    @Test
    void createEvent_Success() {
        // Given
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        // When
        Event result = eventService.createEvent(event);

        // Then
        assertEquals(event, result);
        verify(eventRepository).save(event);
    }

    @Test
    void updateEvent_Success() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        Event updateDetails = new Event();
        updateDetails.setTitle("Updated Title");
        updateDetails.setCategory("CONCERT");

        // When
        Event result = eventService.updateEvent(1L, updateDetails);

        // Then
        assertEquals("Updated Title", result.getTitle());
        assertEquals("CONCERT", result.getCategory());
        verify(eventRepository).save(event);
    }

    @Test
    void deleteEvent_Success() {
        // Given
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        // When
        eventService.deleteEvent(1L);

        // Then
        assertFalse(event.getIsActive());
        verify(eventRepository).save(event);
    }
}