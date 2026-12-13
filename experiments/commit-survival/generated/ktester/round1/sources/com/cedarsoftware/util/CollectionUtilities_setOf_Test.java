package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_setOf_Test {

    /* --------------------------------------------------------------------- *
     *  Helper to obtain the private shared empty set for reference comparison.
     * --------------------------------------------------------------------- */
    private static Set<?> getSharedEmptySet() throws Exception {
        Field f = CollectionUtilities.class.getDeclaredField("unmodifiableEmptySet");
        f.setAccessible(true);
        return (Set<?>) f.get(null);
    }

    private static Stream<Arguments> nullOrEmptyProvider() {
        return Stream.of(// null array
        Arguments.of((Object) null), // empty array – must be wrapped to avoid var‑args expansion
        Arguments.of((Object) new Object[0]));
    }

    private static Stream<Arguments> unmodifiableProvider() {
        return Stream.of(// each array is wrapped in a cast to Object to keep it as a single argument
        Arguments.of((Object) new Object[] { "immutable" }), Arguments.of((Object) new Object[] { "elem" }));
    }

    @Test
    void setOf_NullInput_ReturnsUnmodifiableEmptySet() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null input");
        // The implementation returns a shared unmodifiable empty set; we can verify immutability.
        assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()));
    }

    @Test
    void setOf_EmptyArray_ReturnsUnmodifiableEmptySet() {
        Set<String> result = CollectionUtilities.setOf();
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty for empty array");
        assertThrows(UnsupportedOperationException.class, () -> result.add("x"));
    }

    @Test
    void setOf_NonEmptyArray_ReturnsUnmodifiableSetWithElements() {
        Set<Integer> result = CollectionUtilities.setOf(1, 2, 3);
        assertEquals(3, result.size(), "Set should contain three distinct elements");
        assertTrue(result.containsAll(Set.of(1, 2, 3)), "Set should contain the supplied elements");
        assertThrows(UnsupportedOperationException.class, () -> result.remove(1));
    }

    @Test
    void setOf_DuplicateElements_Deduplicated() {
        Set<String> result = CollectionUtilities.setOf("a", "b", "a", "c", "b");
        assertEquals(3, result.size(), "Duplicates should be removed");
        assertTrue(result.containsAll(Set.of("a", "b", "c")));
    }

    @Test
    void setOf_PreservesInsertionOrder() {
        // LinkedHashSet preserves insertion order, which the method should retain.
        Set<String> result = CollectionUtilities.setOf("first", "second", "third");
        Iterator<String> it = result.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext(), "No more elements should be present");
    }

    @Test
    void setOf_ReturnedSetIsUnmodifiable() {
        Set<String> result = CollectionUtilities.setOf("x", "y");
        assertThrows(UnsupportedOperationException.class, () -> result.add("z"));
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
    }

    /* --------------------------------------------------------------------- *
     *  Null or Empty Input
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => items={0}")
    @MethodSource("nullOrEmptyProvider")
    void setOf_NullOrEmptyInput_ReturnsSharedUnmodifiableEmptySet(Object[] items) throws Exception {
        Set<Object> result = CollectionUtilities.setOf(items);
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null or empty input");
        // Verify that the returned instance is the shared unmodifiable empty set.
        assertSame(getSharedEmptySet(), result, "Should return the shared empty set instance");
        // Verify immutability.
        assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()), "Adding to the empty set must throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------------- *
     *  Single Element
     * --------------------------------------------------------------------- */
    @Test
    void setOf_SingleElement_ReturnsUnmodifiableSetWithOneItem() {
        Set<String> result = CollectionUtilities.setOf("alpha");
        assertEquals(1, result.size(), "Set should contain exactly one element");
        assertTrue(result.contains("alpha"), "Set must contain the supplied element");
        assertThrows(UnsupportedOperationException.class, () -> result.add("beta"), "Set must be unmodifiable");
    }

    /* --------------------------------------------------------------------- *
     *  Multiple Elements (preserve insertion order)
     * --------------------------------------------------------------------- */
    @Test
    void setOf_MultipleElements_PreservesInsertionOrder() {
        Set<String> result = CollectionUtilities.setOf("first", "second", "third");
        assertEquals(3, result.size(), "Set should contain three distinct elements");
        Iterator<String> it = result.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext(), "No more elements expected");
        assertThrows(UnsupportedOperationException.class, () -> result.clear(), "Returned set must be unmodifiable");
    }

    /* --------------------------------------------------------------------- *
     *  Duplicate Elements (deduplication & order)
     * --------------------------------------------------------------------- */
    @Test
    void setOf_DuplicateElements_DeduplicatedAndOrderPreserved() {
        Set<String> result = CollectionUtilities.setOf("dup", "unique", "dup", "another", "unique");
        assertEquals(3, result.size(), "Duplicates should be removed");
        List<String> expectedOrder = List.of("dup", "unique", "another");
        assertIterableEquals(expectedOrder, result, "First occurrence order must be preserved");
    }

    /* --------------------------------------------------------------------- *
     *  Array with Null Elements
     * --------------------------------------------------------------------- */
    @Test
    void setOf_ArrayWithNullElements_IncludesNullAndPreservesOrder() {
        Set<Object> result = CollectionUtilities.setOf(null, "notNull", null);
        assertEquals(2, result.size(), "Set should contain null and the non‑null element");
        Iterator<Object> it = result.iterator();
        assertNull(it.next(), "First element should be null");
        assertEquals("notNull", it.next(), "Second element should be the non‑null value");
        assertFalse(it.hasNext(), "No further elements expected");
        assertTrue(result.contains(null), "Set must contain null");
        assertTrue(result.contains("notNull"), "Set must contain the non‑null element");
    }

    /* --------------------------------------------------------------------- *
     *  Mixed Types (Object generic)
     * --------------------------------------------------------------------- */
    @Test
    void setOf_MixedTypes_ObjectGenericPreservesAllValues() {
        Set<Object> result = CollectionUtilities.setOf("string", 42, true);
        assertEquals(3, result.size(), "All three heterogeneous values must be present");
        List<Object> expected = List.of("string", 42, true);
        assertIterableEquals(expected, result, "Insertion order must be preserved for mixed types");
        assertTrue(result.containsAll(expected), "Set must contain each supplied element");
    }

    /* --------------------------------------------------------------------- *
     *  Large Input (stress test)
     * --------------------------------------------------------------------- */
    @Test
    void setOf_LargeInput_ReturnsCorrectUnmodifiableSet() {
        // Build an array with values 0..99
        Integer[] largeArray = new Integer[100];
        for (int i = 0; i < 100; i++) {
            largeArray[i] = i;
        }
        Set<Integer> result = CollectionUtilities.setOf(largeArray);
        assertEquals(100, result.size(), "Set should contain 100 distinct integers");
        // Verify order by iterating and checking natural order (insertion order == natural order here)
        int expected = 0;
        for (Integer value : result) {
            assertEquals(expected++, value, "Elements must appear in insertion order");
        }
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0), "Returned set must be unmodifiable even for large inputs");
    }

    /* --------------------------------------------------------------------- *
     *  Unmodifiable Behaviour (add attempts)
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => items={0}")
    @MethodSource("unmodifiableProvider")
    void setOf_UnmodifiableBehavior_AttemptToAddThrows(Object[] items) {
        Set<Object> result = CollectionUtilities.setOf(items);
        assertThrows(UnsupportedOperationException.class, () -> result.add("newElement"), "Adding to the returned set must throw UnsupportedOperationException");
    }
}
