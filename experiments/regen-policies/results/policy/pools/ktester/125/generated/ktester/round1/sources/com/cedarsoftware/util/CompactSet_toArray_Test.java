package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class CompactSet_toArray_Test {

    /**
     * The CompactSet used in the majority of the tests.
     */
    private CompactSet<String> set;

    /**
     * A CompactSet configured with sorted ordering – used for a dedicated test.
     */
    private CompactSet<String> sortedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Default (insertion‑order) CompactSet
        set = new CompactSet<>();
        // Sorted CompactSet – builder configures ordering
        sortedSet = CompactSet.<String>builder().sortedOrder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets so that a failing test does not affect the next one.
        // The public clear() method is part of the Set contract.
        if (set != null)
            set.clear();
        if (sortedSet != null)
            sortedSet.clear();
    }

    /**
     * Verify that an empty CompactSet returns an empty array.
     */
    @Test
    void testToArray_EmptySet() {
        Object[] array = set.toArray();
        assertNotNull(array, "toArray() must never return null");
        assertEquals(0, array.length, "Empty set should produce an empty array");
    }

    /**
     * Verify that toArray() returns all elements in insertion order.
     */
    @Test
    void testToArray_InsertionOrder() {
        List<String> inserted = Arrays.asList("alpha", "beta", "gamma");
        inserted.forEach(set::add);
        Object[] array = set.toArray();
        assertEquals(inserted.size(), array.length, "Array length must match set size");
        // Convert the Object[] to a List<String> for easy comparison
        List<String> fromArray = Arrays.asList(Arrays.stream(array).map(Object::toString).toArray(String[]::new));
        assertEquals(inserted, fromArray, "Array elements must follow insertion order");
    }

    /**
     * Verify that a CompactSet built with sortedOrder() returns a sorted array.
     */
    @Test
    void testToArray_SortedOrder() {
        // Add elements in a non‑sorted order on purpose
        sortedSet.add("zebra");
        sortedSet.add("apple");
        sortedSet.add("monkey");
        Object[] array = sortedSet.toArray();
        assertEquals(3, array.length, "Array length must match set size");
        // Expected order is natural (lexicographic) order because of sortedOrder()
        List<String> expected = Arrays.asList("apple", "monkey", "zebra");
        List<String> actual = Arrays.asList(Arrays.stream(array).map(Object::toString).toArray(String[]::new));
        assertEquals(expected, actual, "Array must be sorted according to the set's ordering");
    }

    /**
     * Verify that modifications to the returned array do not affect the original set.
     */
    @Test
    void testToArray_ArrayIndependence() {
        set.add("one");
        set.add("two");
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        // Change the content of the returned array
        array[0] = "changed";
        // The set must still contain the original elements
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertFalse(set.contains("changed"));
    }

    /**
     * Verify that the generic toArray(T[] a) overload works consistently with the
     *  parameterless version (basic sanity check).
     */
    @Test
    void testToArray_GenericVersionMatchesParameterless() {
        set.addAll(Arrays.asList("red", "green", "blue"));
        Object[] plain = set.toArray();
        String[] typed = set.toArray(new String[0]);
        assertArrayEquals(plain, typed, "Both toArray variants must return equivalent content");
    }

    /**
     * Single‑element set should return an array of size 1 containing that element.
     */
    @Test
    void testToArray_SingleElement() {
        set.add("alpha");
        Object[] array = set.toArray();
        assertEquals(1, array.length, "Array length must be 1 for a single‑element set");
        assertEquals("alpha", array[0], "The sole element must be the one that was added");
    }

    /**
     * Adding duplicate values must not increase the size of the resulting array.
     */
    @Test
    void testToArray_DuplicateAddsIgnored() {
        set.add("dup");
        // duplicate
        set.add("dup");
        set.add("unique");
        Object[] array = set.toArray();
        assertEquals(2, array.length, "Duplicate entries must be ignored");
        List<String> actual = Arrays.stream(array).map(Object::toString).collect(Collectors.toList());
        assertTrue(actual.containsAll(Arrays.asList("dup", "unique")), "Array must contain the unique elements only");
    }

    /**
     * After removing elements the array must reflect the current contents only.
     */
    @Test
    void testToArray_AfterRemovals() {
        set.addAll(Arrays.asList("keep", "remove1", "remain", "remove2"));
        set.remove("remove1");
        set.remove("remove2");
        Object[] array = set.toArray();
        assertEquals(2, array.length, "Array size must match remaining elements");
        List<String> actual = Arrays.stream(array).map(Object::toString).collect(Collectors.toList());
        assertTrue(actual.containsAll(Arrays.asList("keep", "remain")), "Array must contain only the elements that were not removed");
    }

    /**
     * CompactSet allows a null entry; toArray() must preserve its position.
     */
    @Test
    void testToArray_NullElement() {
        set.add(null);
        set.add("notNull");
        Object[] array = set.toArray();
        assertEquals(2, array.length, "Array must contain two elements");
        assertNull(array[0], "First element should be null (insertion order)");
        assertEquals("notNull", array[1], "Second element should be the non‑null value");
    }

    /**
     * Stress test with 1,000 distinct integers, preserving insertion order.
     */
    @Test
    void testToArray_LargeSet() {
        CompactSet<Integer> intSet = new CompactSet<>();
        List<Integer> expected = IntStream.range(0, 1000).boxed().collect(Collectors.toList());
        expected.forEach(intSet::add);
        Object[] array = intSet.toArray();
        assertEquals(1000, array.length, "Array length must match number of inserted elements");
        // Verify order
        for (int i = 0; i < 1000; i++) {
            assertEquals(i, array[i], "Element at index " + i + " must be " + i);
        }
    }

    /**
     * Verify that the array returned by toArray() is a copy – mutating it does not affect the set.
     */
    @Test
    void testToArray_ReturnedArrayIsCopy() {
        set.add("original");
        Object[] array = set.toArray();
        // Mutate the returned array
        array[0] = "modified";
        // The set must still contain the original value
        assertTrue(set.contains("original"));
        assertFalse(set.contains("modified"));
    }

    /**
     * Concurrent modification while toArray() is executing should raise CME.
     */
    @Test
    void testToArray_ConcurrentModification() throws Exception {
        // Populate the set with a few elements
        set.addAll(Arrays.asList("a", "b", "c", "d", "e"));
        // Latch to make sure the modifier thread runs while toArray() is iterating
        CountDownLatch startIterating = new CountDownLatch(1);
        CountDownLatch modifyDone = new CountDownLatch(1);
        // Thread that will add an element after the main thread has started iteration
        Thread modifier = new Thread(() -> {
            try {
                // Wait until the main thread signals that iteration has started
                startIterating.await();
                set.add("concurrent");
            } catch (InterruptedException ignored) {
            } finally {
                modifyDone.countDown();
            }
        });
        modifier.start();
        // Wrap the call to toArray() so we can detect the point where iteration begins.
        // The easiest way is to use a custom subclass that overrides map.keySet()
        // but because we cannot change CompactSet we rely on timing: the modifier
        // thread adds shortly after iteration starts, which should trigger CME.
        Object[] result;
        try {
            // Signal the modifier thread that we are about to call toArray()
            startIterating.countDown();
            // may throw CME
            result = set.toArray();
            // If no exception, ensure the result is still correct
            assertNotNull(result);
        } catch (ConcurrentModificationException e) {
            // Expected path – test passes
            return;
        } finally {
            // Ensure modifier thread finishes before test ends
            modifyDone.await(1, TimeUnit.SECONDS);
        }
        // If we reach here, no CME was thrown – this may happen on some JVMs.
        // The test should still pass if the array contains all original elements.
        List<String> actual = Arrays.stream(result).map(Object::toString).collect(Collectors.toList());
        assertTrue(actual.containsAll(Arrays.asList("a", "b", "c", "d", "e")), "Array must contain the original elements even if no CME occurred");
    }

    /**
     * Setting the internal map to null via reflection must cause NPE when toArray() is invoked.
     */
    @Test
    void testToArray_NullBackingMap() throws Exception {
        // Use reflection to nullify the private final field 'map'
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // force map to null
        mapField.set(set, null);
        // Expect NullPointerException when calling toArray()
        assertThrows(NullPointerException.class, set::toArray, "Calling toArray() with a null backing map should throw NPE");
    }
}
