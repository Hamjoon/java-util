package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.*;

class CaseInsensitiveSet_toArray_Test {

    private CaseInsensitiveSet<String> stringSet;

    private CaseInsensitiveSet<Object> mixedSet;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances for each test
        stringSet = new CaseInsensitiveSet<>();
        mixedSet = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        stringSet = null;
        mixedSet = null;
    }

    /**
     * Supplies the test data for {@link #toArray_Parameterized}.
     *
     * The ordering in {@code expected} follows the natural ordering of
     * {@link java.util.concurrent.ConcurrentSkipListMap}'s key set,
     * i.e. case‑insensitive alphabetical order while preserving the original
     * case of the first inserted value.
     */
    private static Stream<Arguments> provideToArrayCases() {
        return Stream.of(// 1. Empty set
        Arguments.of("Empty set returns an empty array", Collections.emptyList(), null, new String[] {}), // 2. Single element
        Arguments.of("Single element set returns that element", List.of("alpha"), null, new String[] { "alpha" }), // 3. Multiple distinct elements – expect case‑insensitive sorted order
        Arguments.of("Multiple distinct elements are returned in case‑insensitive alphabetical order", List.of("cherry", "Apple", "banana"), null, new String[] { "Apple", "banana", "cherry" }), // 4. Case‑insensitive duplicate – only first inserted value retained
        Arguments.of("Adding \"Test\" then \"test\" results in a single entry (first inserted value retained)", List.of("Test", "test"), null, new String[] { "Test" }), // 5. Removal reflects current state
        Arguments.of("After removing an element the array reflects the updated content", List.of("first", "second"), List.of("second"), new String[] { "first" }));
    }

    @Test
    void toArray_EmptySet_ReturnsEmptyArray() {
        Object[] result = stringSet.toArray();
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(0, result.length, "Empty set should produce an empty array");
    }

    @Test
    void toArray_StringElements_PreservesOriginalCaseAndOrder() {
        // Add strings that differ only by case – the set should treat them as equal
        stringSet.add("Apple");
        stringSet.add("banana");
        // duplicate, should not be added
        stringSet.add("APPLE");
        // duplicate, should not be added
        stringSet.add("Banana");
        stringSet.add("Cherry");
        Object[] array = stringSet.toArray();
        // Expected elements are the first occurrence of each case‑insensitive value
        List<String> expected = Arrays.asList("Apple", "banana", "Cherry");
        // The Set's iterator (and thus toArray) preserves insertion order for the underlying map
        assertEquals(expected.size(), array.length, "Array length should match set size");
        assertArrayEquals(expected.toArray(), array, "Array contents should match the inserted elements preserving original case");
    }

    @Test
    void toArray_MixedTypes_ReturnsAllElements() {
        // Populate a set with heterogeneous objects
        mixedSet.add("One");
        mixedSet.add(2);
        mixedSet.add(3L);
        // duplicate of "One" case‑insensitively, should not be added
        mixedSet.add("ONE");
        Object[] result = mixedSet.toArray();
        // Expected: "One", 2, 3L (order follows insertion)
        Object[] expected = new Object[] { "One", 2, 3L };
        assertArrayEquals(expected, result, "Array should contain all distinct elements, respecting case‑insensitive string handling");
    }

    @Test
    void toArray_ConcurrentModificationDoesNotAffectReturnedArray() {
        stringSet.addAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        Object[] snapshot = stringSet.toArray();
        // Modify the set after the snapshot
        stringSet.add("Delta");
        stringSet.remove("Alpha");
        // The snapshot must remain unchanged
        Object[] expected = new Object[] { "Alpha", "Beta", "Gamma" };
        assertArrayEquals(expected, snapshot, "Array returned by toArray() must be a snapshot, not a live view");
    }

    /**
     * Executes a group of scenarios described in the JSON document.
     *
     * @param description human‑readable description of the scenario
     * @param adds        elements to add (in the given order)
     * @param removes     elements to remove after the adds (may be {@code null})
     * @param expected   the exact content that {@code toArray()} must return
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToArrayCases")
    void toArray_Parameterized(String description, List<String> adds, List<String> removes, String[] expected) {
        // arrange – populate the set
        adds.forEach(stringSet::add);
        if (removes != null) {
            removes.forEach(stringSet::remove);
        }
        // act
        Object[] result = stringSet.toArray();
        // assert
        assertArrayEquals(expected, result, description);
    }

    /**
     * Verify that the array returned by {@code toArray()} is a copy – mutating it does not affect the set.
     */
    @Test
    void toArray_ReturnedArrayIsCopy_ModifyingDoesNotAffectSet() {
        // arrange
        stringSet.addAll(Arrays.asList("one", "two", "three"));
        Object[] snapshot = stringSet.toArray();
        // act – mutate the snapshot
        snapshot[0] = "changed";
        // assert – the set remains unchanged
        assertTrue(stringSet.contains("one"), "Changing the returned array must not alter the set");
        assertFalse(stringSet.contains("changed"), "The modified value must not appear in the set");
    }
}
