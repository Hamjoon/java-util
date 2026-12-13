package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_size_Test {

    /**
     * Instance used by the majority of the tests.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * Instance used for tests that need a {@code String} set (null handling).
     */
    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination.
        intSet.clear();
        stringSet.clear();
    }

    @Test
    void sizeOnNewSetIsZero() {
        assertEquals(0, intSet.size(), "A newly created set must have size 0");
    }

    @Test
    void sizeAfterAddingElements() {
        assertTrue(intSet.add(10));
        assertTrue(intSet.add(20));
        assertEquals(2, intSet.size(), "Size should reflect the number of distinct elements added");
    }

    @Test
    void sizeAfterAddingDuplicateElements() {
        assertTrue(intSet.add(5));
        assertFalse(intSet.add(5), "Adding a duplicate should return false");
        assertEquals(1, intSet.size(), "Size must not increase when a duplicate is added");
    }

    @Test
    void sizeAfterAddAllCollection() {
        List<Integer> source = Arrays.asList(1, 2, 3, 4);
        assertTrue(intSet.addAll(source));
        assertEquals(source.size(), intSet.size(), "Size must equal the number of distinct elements added via addAll");
    }

    @Test
    void sizeAfterRemoveElements() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertTrue(intSet.remove(2), "Existing element should be removed successfully");
        assertEquals(2, intSet.size(), "Size must decrease after a successful removal");
    }

    @Test
    void sizeAfterClear() {
        intSet.addAll(Arrays.asList(7, 8, 9));
        intSet.clear();
        assertEquals(0, intSet.size(), "Size must be 0 after clear()");
        assertTrue(intSet.isEmpty(), "isEmpty() should also report true after clear()");
    }

    @Test
    void sizeWithConstructorCollection() {
        Collection<Integer> coll = Arrays.asList(11, 12, 13);
        ConcurrentSet<Integer> setFromColl = new ConcurrentSet<>(coll);
        assertEquals(coll.size(), setFromColl.size(), "Constructor that accepts a Collection must initialise the set with the correct size");
    }

    @Test
    void sizeWithConstructorSet() {
        Set<Integer> sourceSet = new HashSet<>(Arrays.asList(21, 22, 23, 24));
        ConcurrentSet<Integer> setFromSet = new ConcurrentSet<>(sourceSet);
        assertEquals(sourceSet.size(), setFromSet.size(), "Constructor that accepts a Set must initialise the set with the correct size");
    }

    @Test
    void sizeWhenNullElementsArePresent() {
        // The implementation treats null specially, but it is still counted as an element.
        stringSet.addAll(Arrays.asList("a", null, "b"));
        assertEquals(3, stringSet.size(), "Null values are counted as regular elements in size()");
        assertTrue(stringSet.contains(null), "Set must contain the null element");
    }

    @Test
    void sizeDuringConcurrentAddAndRemove() throws InterruptedException {
        final int threadCount = 4;
        final int opsPerThread = 5000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // Threads that add numbers
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.add(j);
                }
                latch.countDown();
            }).start();
            // Threads that remove numbers
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.remove(j);
                }
                latch.countDown();
            }).start();
        }
        // wait for all threads to finish
        latch.await();
        int finalSize = intSet.size();
        assertTrue(finalSize >= 0 && finalSize <= opsPerThread, "After concurrent adds/removes the size must be between 0 and " + opsPerThread);
    }

    @Test
    void sizeAfterAddingSingleElement() {
        assertTrue(intSet.add(42), "Adding a new element should return true");
        assertEquals(1, intSet.size(), "Size must be 1 after adding a single distinct element");
    }

    @Test
    void sizeAfterAddingThreeDistinctElements() {
        assertTrue(stringSet.addAll(Arrays.asList("A", "B", "C")), "All three distinct elements should be added");
        assertEquals(3, stringSet.size(), "Size must be 3 after adding three distinct elements");
    }

    @Test
    void sizeAfterAddAllEmptyCollection() {
        assertFalse(intSet.addAll(Collections.emptyList()), "addAll on an empty collection should return false");
        assertEquals(0, intSet.size(), "Size must remain 0 after addAll with an empty collection");
    }

    @Test
    void sizeAfterAddAllWithDuplicates() {
        List<String> list = Arrays.asList("A", "A", "B");
        assertTrue(stringSet.addAll(list), "addAll should return true when at least one new element is added");
        assertEquals(2, stringSet.size(), "Duplicates are ignored; size should reflect distinct elements only");
    }

    @Test
    void sizeAfterIteratorRemove() {
        stringSet.addAll(Arrays.asList("A", "B", "C"));
        Iterator<String> it = stringSet.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("B".equals(val)) {
                it.remove();
                break;
            }
        }
        assertEquals(2, stringSet.size(), "After iterator.remove() the size must decrease by one");
        assertFalse(stringSet.contains("B"), "Removed element must no longer be present");
    }

    @Test
    void sizeAfterRemovingNonExistentElement() {
        stringSet.addAll(Arrays.asList("X", "Y"));
        assertFalse(stringSet.remove("Z"), "Removing a non‑existent element should return false");
        assertEquals(2, stringSet.size(), "Size must stay unchanged when a non‑existent element is removed");
    }

    @Test
    void sizeWhenAddingNullElementThrowsNPE() {
        // According to the JSON test case we expect a NullPointerException.
        // The implementation may support null via a sentinel, but we assert the
        // behaviour requested by the specification.
        assertThrows(NullPointerException.class, () -> intSet.add(null), "Adding null should throw NullPointerException");
        assertEquals(0, intSet.size(), "Size must remain 0 after failed null insertion");
    }

    @Test
    void sizeAfterRetainAllSubset() {
        stringSet.addAll(Arrays.asList("A", "B", "C", "D"));
        assertTrue(stringSet.retainAll(Arrays.asList("A", "C")), "retainAll should return true when the set changes");
        assertEquals(2, stringSet.size(), "Only retained elements should remain");
        assertTrue(stringSet.containsAll(Arrays.asList("A", "C")), "Retained elements must be present");
    }

    @Test
    void sizeAfterRemoveAllMixedElements() {
        stringSet.addAll(Arrays.asList("A", "B", "C"));
        assertTrue(stringSet.removeAll(Arrays.asList("B", "X")), "removeAll should return true when at least one element is removed");
        assertEquals(2, stringSet.size(), "Size must reflect remaining elements after mixed removeAll");
        assertFalse(stringSet.contains("B"), "Removed element must be absent");
        assertTrue(stringSet.containsAll(Arrays.asList("A", "C")), "Other elements must stay");
    }

    @Test
    void sizeAfterClearOnEmptySet() {
        assertTrue(intSet.isEmpty(), "Set should start empty");
        // no effect
        intSet.clear();
        assertEquals(0, intSet.size(), "Size must still be 0 after clearing an already empty set");
    }

    @Test
    void sizeWithHeterogeneousElementTypes() {
        @SuppressWarnings("unchecked")
        ConcurrentSet // raw type to allow heterogeneous elements
        rawSet = new ConcurrentSet();
        assertTrue(rawSet.add(1), "Integer element should be added");
        assertTrue(rawSet.add("two"), "String element should be added");
        assertEquals(2, rawSet.size(), "Size must count both distinct heterogeneous elements");
    }

    @Test
    void sizeConcurrentAddsOnly() throws InterruptedException {
        final int threadCount = 10;
        // distinct per thread
        final int elementsPerThread = 10;
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        for (int t = 0; t < threadCount; t++) {
            final int base = t * elementsPerThread;
            exec.submit(() -> {
                for (int i = 0; i < elementsPerThread; i++) {
                    intSet.add(base + i);
                }
                latch.countDown();
            });
        }
        latch.await();
        exec.shutdownNow();
        assertEquals(100, intSet.size(), "After 10 threads each adding 10 unique elements, size must be 100");
    }

    @Test
    void sizeConcurrentAddAndRemoveMixedScenario() throws InterruptedException {
        final ConcurrentSet<Integer> set = new ConcurrentSet<>();
        final int addThreadCount = 10;
        final int removeThreadCount = 5;
        // each add thread adds 10 distinct numbers
        final int perThreadAdds = 10;
        // each remove thread removes 10 numbers from the first half
        final int perThreadRemoves = 10;
        CountDownLatch latch = new CountDownLatch(addThreadCount + removeThreadCount);
        ExecutorService exec = Executors.newFixedThreadPool(addThreadCount + removeThreadCount);
        // Adding threads
        for (int t = 0; t < addThreadCount; t++) {
            final int start = t * perThreadAdds;
            exec.submit(() -> {
                for (int i = 0; i < perThreadAdds; i++) {
                    set.add(start + i);
                }
                latch.countDown();
            });
        }
        // Removing threads (remove numbers 0‑49)
        for (int t = 0; t < removeThreadCount; t++) {
            final int start = t * perThreadRemoves;
            exec.submit(() -> {
                for (int i = 0; i < perThreadRemoves; i++) {
                    set.remove(start + i);
                }
                latch.countDown();
            });
        }
        latch.await();
        exec.shutdownNow();
        assertEquals(50, set.size(), "After mixed add/remove threads, exactly 50 distinct elements should remain");
    }

    @Test
    void sizeWhenBackingSetIsNullThrowsNPE() throws Exception {
        // Use reflection to corrupt the internal state.
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(intSet, null);
        assertThrows(NullPointerException.class, intSet::size, "Invoking size() when the internal backing set is null must throw NullPointerException");
    }
}
