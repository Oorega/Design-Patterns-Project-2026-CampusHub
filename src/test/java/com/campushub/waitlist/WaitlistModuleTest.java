
package com.campushub.waitlist;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaitlistModuleTest {

    private ReservationEventPublisher publisher;
    private List<ReservationObserver> observers;
    private List<ReservationObserver> originalObservers;
    private boolean originalInitialized;

    private Field observersField;
    private Field initializedField;

    @BeforeEach
    void setUp() throws Exception {
        publisher = ReservationEventPublisher.getInstance();

        observersField =
                ReservationEventPublisher.class.getDeclaredField("observers");
        observersField.setAccessible(true);

        initializedField =
                WaitlistModule.class.getDeclaredField("initialized");
        initializedField.setAccessible(true);

        observers = (List<ReservationObserver>) observersField.get(publisher);

        originalObservers = new ArrayList<>(observers);
        originalInitialized = initializedField.getBoolean(null);

        observers.clear();
        initializedField.setBoolean(null, false);
    }

    @AfterEach
    void tearDown() throws Exception {
        observers.clear();
        observers.addAll(originalObservers);

        initializedField.setBoolean(null, originalInitialized);
    }

    @Test
    void initRegistersBothObservers() {
        WaitlistModule.init();

        assertEquals(2, observers.size());

        assertTrue(observers.stream()
                .anyMatch(o -> o instanceof NotificationObserver));

        assertTrue(observers.stream()
                .anyMatch(o -> o instanceof WaitlistPromotionObserver));
    }

    @Test
    void callingInitMultipleTimesDoesNotDuplicateObservers() {
        WaitlistModule.init();
        WaitlistModule.init();
        WaitlistModule.init();

        assertEquals(2, observers.size());

        assertEquals(1, observers.stream()
                .filter(o -> o instanceof NotificationObserver)
                .count());

        assertEquals(1, observers.stream()
                .filter(o -> o instanceof WaitlistPromotionObserver)
                .count());
    }

    @Test
    void initSetsInitializedFlagToTrue() throws Exception {
        WaitlistModule.init();

        assertTrue(initializedField.getBoolean(null));
    }
}
