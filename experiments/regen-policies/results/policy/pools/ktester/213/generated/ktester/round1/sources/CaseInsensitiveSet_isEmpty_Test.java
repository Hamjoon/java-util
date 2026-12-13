package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_isEmpty_Test {

    private CaseInsensitiveSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        set = null;
    }

    // Example of a parameterized test for adding duplicate / case‑insensitive adds
    private static Stream<Arguments> duplicateAndCaseInsensitiveProvider() {
        return Stream.of(Arguments.of("alpha", "alpha", false), Arguments.of("Test", "test", false));
    }

    @Test
    void testIsEmptyOnNewSet() {
        assertTrue(set.isEmpty(), "A newly created set should be empty");
    }

    @Test
    void testIsEmptyAfterAddingElement() {
        set.add("Seven");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
    }

    @Test
    void testIsEmptyAfterRemovingElementWithDifferentCase() {
        set.add("Seven");
        // removal with different case should succeed because of case‑insensitive handling
        set.remove("SEVEN");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element, regardless of case");
    }

    @Test
    void testIsEmptyAfterMultipleOperations() {
        // add several elements of mixed case
        set.add("One");
        set.add("Two");
        set.add("Three");
        assertFalse(set.isEmpty(), "Set should not be empty after adding multiple elements");
        // remove using different case variations
        set.remove("one");
        set.remove("TWO");
        assertFalse(set.isEmpty(), "Set should still contain one element after removing two");
        set.remove("THREE");
        assertTrue(set.isEmpty(), "Set should be empty after removing all elements");
    }

    @Test
    void testIsEmptyAfterClearingNonEmptySet() {
        set.add("a");
        set.add("b");
        set.clear();
        assertTrue(set.isEmpty(), "After clear() the set must report empty");
    }

    @Test
    void testIsEmptyAfterRemovingOnlyElement() {
        set.add("solo");
        set.remove("solo");
        assertTrue(set.isEmpty(), "Removing the only element should leave the set empty");
    }

    @Test
    void testIsEmptyAfterRemovingSomeButNotAllElements() {
        set.addAll(Arrays.asList("a", "b", "c"));
        set.remove("b");
        assertFalse(set.isEmpty(), "Set should still be non‑empty after removing a subset of elements");
    }

    @Test
    void testIsEmptyAfterRetainAllLeavesEmpty() {
        set.addAll(Arrays.asList("x", "y"));
        // retain an empty collection -> all elements removed
        set.retainAll(Collections.emptyList());
        assertTrue(set.isEmpty(), "retainAll(empty) must empty the set");
    }

    @Test
    void testIsEmptyNullHandlingIfAllowed() {
        // The implementation permits null keys (backed by a map that allows null)
        set.add(null);
        assertFalse(set.isEmpty(), "Adding a null element should make the set non‑empty");
    }

    @Test
    void testIsEmptyAfterAddingDuplicateElement() {
        set.add("alpha");
        // duplicate, should not increase size
        set.add("alpha");
        assertFalse(set.isEmpty(), "Set with a duplicate addition must still be non‑empty");
        assertEquals(1, set.size(), "Duplicate addition must not increase size");
    }

    @Test
    void testIsEmptyAfterAddingElementWithDifferentCase() {
        set.add("Test");
        // case‑insensitive, second add is a no‑op
        set.add("test");
        assertFalse(set.isEmpty(), "Case‑insensitive duplicate must not affect emptiness");
        assertEquals(1, set.size(), "Case‑insensitive duplicate must not increase size");
    }

    @Test
    void testIsEmptyAddAllEmptyCollection() {
        set.addAll(Collections.emptyList());
        assertTrue(set.isEmpty(), "addAll with an empty collection must leave the set empty");
    }

    @Test
    void testIsEmptyAddAllWithExistingElements() {
        set.addAll(Arrays.asList("x", "y"));
        set.addAll(Arrays.asList("x", "z"));
        assertFalse(set.isEmpty(), "addAll that adds new elements must keep the set non‑empty");
        assertEquals(3, set.size(), "Set should contain x, y, z");
    }

    @Test
    void testIsEmptyRemoveNonExistentElement() {
        set.addAll(Arrays.asList("a", "b"));
        // not present
        boolean removed = set.remove("c");
        assertFalse(removed, "remove of non‑existent element should return false");
        assertFalse(set.isEmpty(), "Set should remain non‑empty after failed removal");
    }

    @Test
    void testIsEmptyClearOnAlreadyEmptySet() {
        // no‑op on empty set
        set.clear();
        assertTrue(set.isEmpty(), "Clearing an already empty set must keep it empty");
    }

    @Test
    void testIsEmptyRetainAllKeepsAllElements() {
        set.addAll(Arrays.asList("p", "q"));
        set.retainAll(Arrays.asList("p", "q", "r"));
        assertFalse(set.isEmpty(), "retainAll that retains all existing elements must keep set non‑empty");
        assertEquals(2, set.size(), "Set size must stay unchanged");
    }

    @Test
    void testIsEmptyIteratorRemoveLastElement() {
        set.add("solo");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator must have the sole element");
        it.next();
        it.remove();
        assertTrue(set.isEmpty(), "After iterator.remove() of the only element, set must be empty");
    }

    @Test
    void testIsEmptyIteratorRemoveOneOfMultipleElements() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.iterator();
        // advance to second element ("b")
        // "a"
        it.next();
        // "b"
        it.next();
        // remove "b"
        it.remove();
        assertFalse(set.isEmpty(), "Set must still contain elements after removing one of many");
        assertEquals(2, set.size(), "Size must be reduced by one");
    }

    @Test
    void testIsEmptyIteratorRemoveThenClear() {
        set.add("only");
        Iterator<String> it = set.iterator();
        it.next();
        // set becomes empty
        it.remove();
        // clear on already empty set (no‑op)
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after iterator removal followed by clear()");
    }

    @Test
    void testIsEmptyUnderlyingMapNullPointerException() throws Exception {
        // Replace the internal map with null via reflection
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        assertThrows(NullPointerException.class, () -> set.isEmpty(), "Calling isEmpty() when internal map is null must throw NPE");
    }

//     @Test
//     void testIsEmptyUnderlyingMapUnsupportedOperationException() throws Exception {
//         // Mock a Map that throws UnsupportedOperationException on isEmpty()
//         @SuppressWarnings("unchecked")
//         Map<String, Object> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("unsupported"));
//         // Inject the mock into the set
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(set, mockMap);
//         assertThrows(UnsupportedOperationException.class, () -> set.isEmpty(), "isEmpty() must propagate UnsupportedOperationException from the backing map");
//     }

//     @Test
//     void testIsEmptyUnderlyingMapRuntimeException() throws Exception {
//         // Mock a Map that throws a generic RuntimeException on isEmpty()
//         @SuppressWarnings("unchecked")
//         Map<String, Object> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new RuntimeException("generic runtime"));
//         // Inject the mock into the set
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(set, mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> set.isEmpty(), "isEmpty() must propagate RuntimeException from the backing map");
//         assertEquals("generic runtime", ex.getMessage());
//     }

    @ParameterizedTest(name = "add \"{0}\" then \"{1}\" → isEmpty={2}")
    @MethodSource("duplicateAndCaseInsensitiveProvider")
    void testIsEmptyAfterDuplicateOrCaseInsensitiveAdd(String first, String second, boolean expectedEmpty) {
        set.add(first);
        set.add(second);
        assertEquals(expectedEmpty, set.isEmpty(), "After adding \"" + first + "\" then \"" + second + "\" the emptiness should be " + expectedEmpty);
    }
}