package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_comparator_Test {

    /**
     * Map created with an explicit comparator
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> mapWithComparator;

    /**
     * Map created with the no‑arg constructor (no comparator supplied)
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> mapDefault;

    @BeforeEach
    void setupBeforeEach() {
        // Comparator that orders strings by length, then natural order
        Comparator<String> lengthThenNatural = (a, b) -> {
            if (a == null && b == null)
                return 0;
            // null considered last per class contract
            if (a == null)
                return 1;
            if (b == null)
                return -1;
            int cmp = Integer.compare(a.length(), b.length());
            return (cmp != 0) ? cmp : a.compareTo(b);
        };
        mapWithComparator = new ConcurrentNavigableMapNullSafe<>(lengthThenNatural);
        mapDefault = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        mapWithComparator = null;
        mapDefault = null;
    }

    @Test
    void comparator_returnsProvidedComparator() {
        // GIVEN the map was constructed with a specific comparator (set up in @BeforeEach)
        // WHEN we retrieve the comparator via the public method
        Comparator<? super String> returned = mapWithComparator.comparator();
        // THEN the returned comparator should be the same instance we supplied
        assertNotNull(returned, "Comparator should not be null when one was supplied");
        assertSame(mapWithComparator.comparator(), returned, "The comparator method should return the original comparator instance");
    }

    @Test
    void comparator_returnsNullWhenNoComparatorSupplied() {
        // GIVEN a map created via the no‑arg constructor (no comparator provided)
        // WHEN we call comparator()
        Comparator<? super String> returned = mapDefault.comparator();
        // THEN the result must be null according to the class contract
        assertNull(returned, "Comparator should be null for maps constructed without an explicit comparator");
    }

    @Test
    void comparator_returnsCustomIntegerDescendingComparator() {
        // Comparator that reverses natural integer order
        Comparator<Integer> descending = Comparator.<Integer>reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(descending);
        // The method must return the exact same instance
        assertSame(descending, map.comparator(), "Comparator should be the exact instance supplied at construction");
    }

    @Test
    void comparator_returnsComplexStringComparator() {
        // Comparator that orders strings by length, then lexicographically
        Comparator<String> complex = (a, b) -> {
            int lenCmp = Integer.compare(a.length(), b.length());
            return (lenCmp != 0) ? lenCmp : a.compareTo(b);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(complex);
        assertSame(complex, map.comparator(), "Comparator should be returned unchanged");
    }

    @Test
    void comparator_reflectionInjectionReturnsInjectedComparator() throws Exception {
        // Create map with default constructor (originalComparator == null)
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        // Create a mock comparator (using a simple lambda for clarity)
        Comparator<Integer> injected = (a, b) -> a - b;
        // Use reflection to set the private field `originalComparator`
        Field field = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
        field.setAccessible(true);
        field.set(map, injected);
        // Verify that comparator() now returns the injected instance
        assertSame(injected, map.comparator(), "After reflection injection, comparator() must return the injected instance");
    }

    @Test
    void comparator_subMapViewExposesOriginalComparator() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(natural);
        // Populate map with a few entries to make subMap meaningful
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");
        // Obtain a subMap view
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(1, true, 5, false);
        // The sub‑map must expose the same comparator instance
        assertSame(natural, sub.comparator(), "Sub‑map view should return the original comparator instance");
    }

    @Test
    void comparator_descendingMapViewKeepsNullWhenNaturalOrdering() {
        // Map constructed without explicit comparator (natural ordering)
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        // Obtain a descending view
        ConcurrentNavigableMap<String, Integer> descending = map.descendingMap();
        // The comparator of the descending view must still be null (no reversed comparator is created)
        assertNull(descending.comparator(), "Descending view of a naturally ordered map should still return null comparator");
    }

    @Test
    void comparator_exceptionThrowingImplementationIsReturnedUninvoked() {
        // Comparator that throws on any compare call
        Comparator<Integer> exploding = (a, b) -> {
            throw new RuntimeException("compare called");
        };
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(exploding);
        // Calling comparator() must not trigger the exception
        assertSame(exploding, map.comparator(), "Comparator method must return the stored instance without invoking it");
    }

    @Test
    void comparator_worksForNonComparableKeyType_UUID() {
        // Comparator that orders UUIDs by their least‑significant bits
        Comparator<UUID> uuidComparator = Comparator.comparingLong(UUID::getLeastSignificantBits);
        ConcurrentNavigableMapNullSafe<UUID, String> map = new ConcurrentNavigableMapNullSafe<>(uuidComparator);
        assertSame(uuidComparator, map.comparator(), "Comparator for UUID keys should be returned unchanged");
    }

    @Test
    void comparator_identityRemainsAfterConcurrentModifications() throws Exception {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(reverse);
        int threadCount = 8;
        int keysPerThread = 250;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger keyGenerator = new AtomicInteger(0);
        // Each thread inserts a distinct set of keys
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    for (int j = 0; j < keysPerThread; j++) {
                        int key = keyGenerator.incrementAndGet();
                        map.put(key, "value-" + key);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // After concurrent puts, the comparator must still be the original instance
        assertSame(reverse, map.comparator(), "Concurrent modifications must not replace the stored comparator");
    }
}
