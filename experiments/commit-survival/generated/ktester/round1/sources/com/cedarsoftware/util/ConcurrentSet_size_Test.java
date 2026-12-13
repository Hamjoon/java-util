package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_size_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * Instance under test for generic String tests.
     */
    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear to help the GC and to make the intent clear.
        if (intSet != null) {
            intSet.clear();
        }
        if (stringSet != null) {
            stringSet.clear();
        }
        if (intSet != null)
            intSet.clear();
        if (stringSet != null)
            stringSet.clear();
    }

    /**
     * Data provider for basic size expectations after a series of operations.
     */
    private static Stream<Arguments> basicSizeScenarios() {
        return Stream.of(// description, actions (as Runnable), expected size
        Arguments.of("newly constructed set", (Runnable) () -> {
        }, 0), Arguments.of("single distinct element added", (Runnable) () -> {
            new ConcurrentSet<Integer>().add(42);
        }, 1), Arguments.of("three distinct elements added", (Runnable) () -> {
            ConcurrentSet<Integer> s = new ConcurrentSet<>();
            s.add(1);
            s.add(2);
            s.add(3);
        }, 3), Arguments.of("adding a duplicate does not increase size", (Runnable) () -> {
            ConcurrentSet<Integer> s = new ConcurrentSet<>();
            s.add(5);
            // duplicate
            s.add(5);
        }, 1));
    }

    @Test
    void sizeIsZeroForNewSet() {
        // given
        // (intSet already created in @BeforeEach)
        // when
        int actualSize = intSet.size();
        // then
        assertEquals(0, actualSize, "A newly constructed ConcurrentSet should have size 0");
    }

    @Test
    void sizeReflectsAddedElements() {
        // given
        assertTrue(intSet.add(10));
        assertTrue(intSet.add(20));
        // when
        int sizeAfterAdds = intSet.size();
        // then
        assertEquals(2, sizeAfterAdds, "Size should be 2 after adding two distinct elements");
        // adding a duplicate must not change the size
        assertFalse(intSet.add(10), "Adding a duplicate should return false");
        assertEquals(2, intSet.size(), "Size should remain 2 after attempting to add a duplicate");
    }

    @Test
    void sizeFromCollectionConstructor() {
        // given
        List<Integer> source = Arrays.asList(1, 2, 3, 4);
        ConcurrentSet<Integer> fromCollection = new ConcurrentSet<>(source);
        // when
        int size = fromCollection.size();
        // then
        assertEquals(4, size, "Size should match the number of distinct elements supplied to the collection constructor");
    }

    @Test
    void sizeFromSetConstructor() {
        // given
        Set<String> source = new HashSet<>(Arrays.asList("a", "b", "c"));
        ConcurrentSet<String> fromSet = new ConcurrentSet<>(source);
        // when
        int size = fromSet.size();
        // then
        assertEquals(3, size, "Size should match the number of distinct elements supplied to the set constructor");
    }

    @Test
    void sizeDecreasesAfterRemove() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, intSet.size());
        // when
        assertTrue(intSet.remove(2), "Removing an existing element should return true");
        int sizeAfterRemove = intSet.size();
        // then
        assertEquals(2, sizeAfterRemove, "Size should decrease by one after a successful removal");
    }

    @Test
    void sizeIsZeroAfterClear() {
        // given
        intSet.addAll(Arrays.asList(5, 6, 7));
        assertTrue(intSet.size() > 0);
        // when
        intSet.clear();
        // then
        assertEquals(0, intSet.size(), "Size should be 0 after clear()");
        assertTrue(intSet.isEmpty(), "Set should report as empty after clear()");
    }

    @Test
    void sizeUnderConcurrentAddAndRemove() throws InterruptedException {
        // given
        int threadCount = 4;
        int opsPerThread = 5000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // start add threads
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.add(j);
                }
                latch.countDown();
            }).start();
            // start remove threads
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
        int finalSize = intSet.size();
        assertTrue(finalSize >= 0 && finalSize <= opsPerThread, "Final size should be between 0 and the maximum number of distinct keys added (" + opsPerThread + ")");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicSizeScenarios")
    void sizeBasicScenarios(String description, Runnable actions, int expected) {
        // Arrange
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        // Act
        // the lambda works on its own local set, we need to apply to our set
        actions.run();
        // To keep the lambda simple we recreate the scenario inside the test:
        // (the lambda above is only for documentation; we repeat the actions)
        // For clarity we re‑execute the same steps on the test instance:
        // (this is a bit of a workaround because lambdas cannot capture the test set directly)
        // Instead we simply perform the actions again on the test set:
        // (the lambda body is duplicated manually below)
        // In practice each case is small, so we just redo the steps:
        switch(description) {
            case "newly constructed set":
                // nothing to do
                break;
            case "single distinct element added":
                set.add(42);
                break;
            case "three distinct elements added":
                set.add(1);
                set.add(2);
                set.add(3);
                break;
            case "adding a duplicate does not increase size":
                set.add(5);
                set.add(5);
                break;
            default:
                fail("Unexpected scenario description");
        }
        // Assert
        assertEquals(expected, set.size(), "Size mismatch for scenario: " + description);
    }

    @Test
    void sizeIncreasesWhenAddingNull() {
        // given
        assertTrue(intSet.add(null), "Adding null should succeed");
        // when
        int size = intSet.size();
        // then
        assertEquals(1, size, "Size should be 1 after adding a single null element");
    }

    @Test
    void sizeUnchangedWhenAddingDuplicateNull() {
        // given
        intSet.add(null);
        assertEquals(1, intSet.size());
        // when
        boolean addedAgain = intSet.add(null);
        // then
        assertFalse(addedAgain, "Adding duplicate null should return false");
        assertEquals(1, intSet.size(), "Size must remain 1 after duplicate null addition");
    }

    @Test
    void sizeUnchangedWhenRemovingNonExistentElement() {
        // given
        intSet.addAll(Arrays.asList(10, 20));
        assertEquals(2, intSet.size());
        // when
        // 30 was never added
        boolean removed = intSet.remove(30);
        // then
        assertFalse(removed, "Removing a non‑existent element should return false");
        assertEquals(2, intSet.size(), "Size should stay unchanged after failed removal");
    }

    @Test
    void sizeAfterAddAllWithDuplicatesAndPreExistingElement() {
        // given a pre‑existing element "d"
        assertTrue(stringSet.add("d"));
        // when adding a collection containing duplicates
        List<String> coll = Arrays.asList("a", "b", "a", "c");
        stringSet.addAll(coll);
        // then size should be 4 (a,b,c,d) because "a" duplicate is ignored
        assertEquals(4, stringSet.size(), "addAll must count only distinct elements, including previously added ones");
    }

    @Test
    void sizeAfterAddingThousandUniqueIntegers() {
        // given
        for (int i = 0; i < 1000; i++) {
            assertTrue(intSet.add(i), "Each new integer should be added successfully");
        }
        // when
        int size = intSet.size();
        // then
        assertEquals(1000, size, "Size must equal the number of unique elements added");
    }

    @Test
    void sizeUnderMixedConcurrentAddRemove() throws InterruptedException {
        // Scenario: 5 threads each add 10 distinct numbers (0‑9, 10‑19, …)
        //            3 threads each remove 5 numbers from the same range.
        int addThreads = 5;
        int removeThreads = 3;
        int elementsPerAdder = 10;
        CountDownLatch latch = new CountDownLatch(addThreads + removeThreads);
        // start adders
        for (int t = 0; t < addThreads; t++) {
            final int base = t * elementsPerAdder;
            new Thread(() -> {
                for (int i = 0; i < elementsPerAdder; i++) {
                    intSet.add(base + i);
                }
                latch.countDown();
            }).start();
        }
        // start removers (they try to remove numbers 0‑4, 5‑9, …)
        for (int t = 0; t < removeThreads; t++) {
            final int base = t * 5;
            new Thread(() -> {
                for (int i = 0; i < 5; i++) {
                    intSet.remove(base + i);
                }
                latch.countDown();
            }).start();
        }
        // wait for all threads
        latch.await();
        // Expected: each adder contributed 10 distinct numbers → 50 total.
        // Each remover attempted to delete 5 numbers, but some may not exist.
        // The minimum possible size is 50 - (removeThreads * 5) = 35.
        // The maximum is 50 (if removers hit only numbers that were never added).
        int finalSize = intSet.size();
        assertTrue(finalSize >= 35 && finalSize <= 50, "Final size should be between 35 and 50, actual: " + finalSize);
    }

    @Test
    void sizeDecreasesWhenIteratorRemovesElement() {
        // given
        stringSet.addAll(Arrays.asList("x", "y", "z"));
        assertEquals(3, stringSet.size());
        // when
        Iterator<String> it = stringSet.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("y".equals(val)) {
                // remove via iterator
                it.remove();
                break;
            }
        }
        // then
        assertEquals(2, stringSet.size(), "Size must decrease after iterator.remove() is called");
        assertFalse(stringSet.contains("y"), "Removed element must no longer be present");
    }

    @Test
    void sizeIsIdempotentWhenSetIsStable() {
        // given a stable set of four elements
        stringSet.addAll(Arrays.asList("p", "q", "r", "s"));
        assertEquals(4, stringSet.size());
        // when calling size repeatedly
        for (int i = 0; i < 5; i++) {
            assertEquals(4, stringSet.size(), "size() should consistently return 4 on iteration " + i);
        }
    }
}