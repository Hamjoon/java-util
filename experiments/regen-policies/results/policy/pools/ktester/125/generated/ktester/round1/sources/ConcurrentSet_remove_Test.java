package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_remove_Test {

    /**
     * The set used in the tests – re‑created before each test method.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * The set used for {@code null} handling tests – re‑created before each test method.
     */
    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @Test
    void removeExistingElement_returnsTrue_andElementIsGone() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        // when
        boolean removed = intSet.remove(20);
        // then
        assertTrue(removed, "remove() should return true for an existing element");
        assertFalse(intSet.contains(20), "Set must no longer contain the removed element");
        assertEquals(2, intSet.size(), "Size must reflect the removal");
    }

    @Test
    void removeNonExistingElement_returnsFalse_andSetUnchanged() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean removed = intSet.remove(99);
        // then
        assertFalse(removed, "remove() should return false when the element is absent");
        assertEquals(3, intSet.size(), "Size must stay unchanged");
        assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3)), "All original elements must still be present");
    }

    @Test
    void removeNullElement_whenNullWasAdded_returnsTrue() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        assertTrue(stringSet.contains(null), "Precondition: set must contain null");
        // when
        boolean removed = stringSet.remove(null);
        // then
        assertTrue(removed, "remove(null) should return true when null is present");
        assertFalse(stringSet.contains(null), "Set must no longer contain null");
        assertEquals(2, stringSet.size(), "Size must be reduced by one");
    }

    @Test
    void removeNullElement_whenNullWasNotAdded_returnsFalse() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        assertFalse(stringSet.contains(null), "Precondition: set must not contain null");
        // when
        boolean removed = stringSet.remove(null);
        // then
        assertFalse(removed, "remove(null) should return false when null is absent");
        assertEquals(2, stringSet.size(), "Size must stay unchanged");
    }

    @Test
    void removeFromEmptySet_returnsFalse() {
        // given – intSet is freshly created and empty
        // when
        boolean removed = intSet.remove(5);
        // then
        assertFalse(removed, "remove() on an empty set should return false");
        assertTrue(intSet.isEmpty(), "Set must remain empty");
    }

    @Test
    void concurrentRemoveWhileAdding_otherThreadsDoNotCorruptSet() throws InterruptedException {
        // given
        int threadCount = 4;
        int opsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // start adders
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.add(j);
                }
                latch.countDown();
            }).start();
            // start removers
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.remove(j);
                }
                latch.countDown();
            }).start();
        }
        // when
        // wait for all threads to finish
        latch.await();
        // then
        // The size can be anywhere from 0 up to opsPerThread (if some adds outrun removes)
        assertTrue(intSet.size() >= 0 && intSet.size() <= opsPerThread, "Set size after concurrent add/remove must be within expected bounds");
    }

    @Test
    void removeAllUsesRemoveInternally_behaviourMatchesRemove() {
        // This test validates the contract that removeAll delegates to remove()
        // by exercising a scenario where removeAll should succeed only for elements
        // that are actually present.
        // given
        List<Integer> initial = Arrays.asList(1, 2, 3, 4);
        intSet.addAll(initial);
        // 99 is not present
        List<Integer> toRemove = Arrays.asList(2, 4, 99);
        // when
        boolean changed = intSet.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should report modification when at least one element is removed");
        assertFalse(intSet.contains(2), "Element 2 must be removed");
        assertFalse(intSet.contains(4), "Element 4 must be removed");
        assertTrue(intSet.containsAll(Arrays.asList(1, 3)), "Elements 1 and 3 must remain");
        assertEquals(2, intSet.size(), "Size must reflect the two successful removals");
    }

    /**
     * Verify that passing an object of a type that cannot be cast to the set's generic type
     * results in a {@link ClassCastException}. The cast happens inside {@code remove(Object)}.
     */
    @Test
    void removeElementOfIncompatibleType_throwsClassCastException() {
        // given – a set of Integer
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(ClassCastException.class, () -> intSet.remove("string"), "remove(String) on a ConcurrentSet<Integer> must throw ClassCastException");
    }

    /**
     * Remove an element that is added concurrently by another thread just before the removal.
     * Even under this race, {@code remove} must succeed and return {@code true}.
     */
    @Test
    void removeElementAfterConcurrentAddition_returnsTrue() throws InterruptedException {
        // given – the set is initially empty
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch addedLatch = new CountDownLatch(1);
        Thread adder = new Thread(() -> {
            try {
                // wait until the main thread signals start
                startLatch.await();
                // add the element that will be removed
                intSet.add(7);
                // signal that the add has happened
                addedLatch.countDown();
            } catch (InterruptedException ignored) {
            }
        });
        adder.start();
        // when – signal the adder to run and wait for the element to be added
        // let the adder thread proceed
        startLatch.countDown();
        // ensure the element is present before removal
        addedLatch.await();
        boolean removed = intSet.remove(7);
        // then
        assertTrue(removed, "remove(7) should return true when the element was added concurrently");
        assertFalse(intSet.contains(7), "Set must no longer contain the element after removal");
    }
}
