
package com.campushub.waitlist;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationEventPublisherTest {

    private ReservationEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = ReservationEventPublisher.getInstance();
    }

    @Test
    void getInstanceReturnsSameInstance() {
        ReservationEventPublisher another =
                ReservationEventPublisher.getInstance();

        assertSame(publisher, another);
    }

    @Test
    void subscribedObserverReceivesPublishedEvent() {
        List<ReservationEvent> events = new ArrayList<>();

        ReservationObserver observer = events::add;

        publisher.subscribe(observer);

        try {
            ReservationEvent event = new ReservationEvent(
                    EventType.WAITLIST_OFFER,
                    10, 20, 30, "Test message"
            );

            publisher.publish(event);

            assertEquals(1, events.size());
            assertSame(event, events.get(0));
        } finally {
            publisher.unsubscribe(observer);
        }
    }

    @Test
    void unsubscribedObserverDoesNotReceiveEvents() {
        List<ReservationEvent> events = new ArrayList<>();

        ReservationObserver observer = events::add;

        publisher.subscribe(observer);
        publisher.unsubscribe(observer);

        publisher.publish(new ReservationEvent(
                EventType.SLOT_RELEASED,
                1, 2, 3, "Released"
        ));

        assertTrue(events.isEmpty());
    }

    @Test
    void allSubscribedObserversReceiveEvent() {
        List<ReservationEvent> firstEvents = new ArrayList<>();
        List<ReservationEvent> secondEvents = new ArrayList<>();

        ReservationObserver first = firstEvents::add;
        ReservationObserver second = secondEvents::add;

        publisher.subscribe(first);
        publisher.subscribe(second);

        try {
            ReservationEvent event = new ReservationEvent(
                    EventType.SLOT_RELEASED,
                    1, 2, 3, "Released"
            );

            publisher.publish(event);

            assertEquals(1, firstEvents.size());
            assertEquals(1, secondEvents.size());
            assertSame(event, firstEvents.get(0));
            assertSame(event, secondEvents.get(0));
        } finally {
            publisher.unsubscribe(first);
            publisher.unsubscribe(second);
        }
    }

    @Test
    void eventStoresAllProvidedValues() {
        ReservationEvent event = new ReservationEvent(
                EventType.WAITLIST_OFFER,
                5, 10, 15, "Available slot"
        );

        assertEquals(EventType.WAITLIST_OFFER, event.getType());
        assertEquals(5, event.getReservationId());
        assertEquals(10, event.getResourceId());
        assertEquals(15, event.getUserId());
        assertEquals("Available slot", event.getMessage());
    }
}
