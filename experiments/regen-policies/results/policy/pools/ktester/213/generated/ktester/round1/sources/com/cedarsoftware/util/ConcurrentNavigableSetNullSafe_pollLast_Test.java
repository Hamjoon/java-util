package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_pollLast_Test {

    /**
     * Supplies the arguments for {@link #pollLastVariousScenarios(List, String, String)}.
     *
     * The data mirrors the JSON test cases supplied in the prompt.
     */
    static Stream<Arguments> pollLastProvider() {
        return Stream.of(// Empty set → pollLast returns null
        Arguments.of(Collections.emptyList(), null, "When the set is empty, pollLast() should return null"), // Single non‑null element "apple"
        Arguments.of(List.of("apple"), "apple", "Set contains a single non‑null element \"apple\"; pollLast() should return that element"), // Multiple elements ("banana", "apple", "cherry") → highest is "cherry"
        Arguments.of(List.of("banana", "apple", "cherry"), "cherry", "Set contains multiple elements; pollLast() must return the highest element according to natural ordering"), // Only a null element
        Arguments.of(List.of((String) null), null, "Set contains only a null element; pollLast() should return null after unmasking"), // Null element together with other elements – null is treated as the greatest element
        Arguments.of(List.of(null, "apple", "orange"), null, "Set contains a null element and other non‑null elements; pollLast() should return null (the masked null is the greatest)"));
    }

    @Test
    void pollLastReturnsAndRemovesHighestElement_NaturalOrder() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        // natural order – null is treated as the greatest element (see iterator test)
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        assertEquals(4, set.size());
        // pollLast should return the null sentinel (i.e., the null element)
        String last = set.pollLast();
        assertNull(last, "pollLast should return null when null is the highest element");
        assertEquals(3, set.size());
        assertFalse(set.contains(null));
        // Remaining highest element should now be "cherry"
        assertEquals("cherry", set.last());
    }

    @Test
    void pollLastRespectsCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0 (treated as smallest)
        assertTrue(set.add(null));
        assertEquals(4, set.size());
        // With the length comparator, the highest element is the longest string: "banana"
        String last = set.pollLast();
        assertEquals("banana", last);
        assertEquals(3, set.size());
        assertFalse(set.contains("banana"));
        // Next highest should be "apple"
        assertEquals("apple", set.last());
    }

    @Test
    void pollLastOnEmptySetReturnsNull() {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        Integer result = set.pollLast();
        assertNull(result, "pollLast on an empty set should return null");
    }

    @Test
    void pollLastRemovesOnlyElement() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("solo"));
        assertEquals(1, set.size());
        String removed = set.pollLast();
        assertEquals("solo", removed);
        assertTrue(set.isEmpty(), "Set should be empty after polling the only element");
    }

    @Test
    void pollLastHandlesMultipleNullsCorrectly() {
        // The set allows only one null element (as a Set), but we verify that
        // pollLast still returns null when it is present.
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add("a");
        set.add("b");
        // Current order: "a", "b", null (null is highest)
        assertEquals(null, set.pollLast());
        // After removing null, highest becomes "b"
        assertEquals("b", set.pollLast());
        assertEquals("a", set.pollLast());
        assertTrue(set.isEmpty());
    }

    /**
     * Executes a series of scenarios defined in the JSON test data.
     *
     * @param elements   the elements to add to the set (null values are allowed)
     * @param expected   the expected result of {@code pollLast()} (null means the method should return null)
     * @param description a short description of the scenario (used only for the test name)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("pollLastProvider")
    void pollLastVariousScenarios(List<String> elements, String expected, String description) {
        // Build the set with the supplied elements
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        for (String e : elements) {
            // add(null) is allowed – it will be masked internally
            set.add(e);
        }
        // Exercise the method under test
        String actual = set.pollLast();
        // Verify the result matches the expectation
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }

    @Test
    void pollLastMultipleCalls() {
        // Initialise the set with three distinct elements
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        // First call removes the highest element ("c")
        assertEquals("c", set.pollLast(), "First pollLast() should return \"c\"");
        // Second call should now return the next highest element ("b")
        assertEquals("b", set.pollLast(), "Second pollLast() should return \"b\"");
        // Third call returns the remaining element
        assertEquals("a", set.pollLast(), "Third pollLast() should return \"a\"");
        // The set is now empty
        assertTrue(set.isEmpty(), "Set should be empty after polling all elements");
    }

    @Test
    void pollLastNullInternalSetThrowsNPE() throws Exception {
        // Create a normal instance
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private internalSet field to null
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(set, null);
        // Expect a NullPointerException when pollLast() tries to delegate to the null internalSet
        assertThrows(NullPointerException.class, set::pollLast, "Calling pollLast() when internalSet is null should throw NullPointerException");
    }
}
