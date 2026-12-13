package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_remove_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private CaseInsensitiveSet<Object> set;

    /**
     * Runs before each test method – prepares a known‑state set.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new CaseInsensitiveSet<>();
        // Populate with a mixture of String (different cases) and non‑String values.
        set.add("One");
        set.add("Two");
        set.add("Three");
        set.add(42);
        // The underlying map permits null keys; behaviour is exercised.
        set.add(null);
    }

    /**
     * Runs after each test method – clears references.
     */
    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    /**
     * Provides a matrix of removal scenarios:
     * <ul>
     *   <li>initial elements in the set</li>
     *   <li>object passed to {@code remove}</li>
     *   <li>expected boolean result</li>
     *   <li>expected size after the call</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> removalScenarios() {
        return Stream.of(// Remove existing element
        arguments(List.of("alpha"), "alpha", true, 0), // Remove non‑existing element
        arguments(List.of("alpha"), "beta", false, 1), // Remove from an empty set
        arguments(Collections.emptyList(), "gamma", false, 0), // Remove null element when null is present
        arguments(Collections.singletonList((Object) null), null, true, 0), // Remove null element when null is absent
        arguments(List.of("one", "two"), null, false, 2), // Remove object of incompatible type (Integer not present)
        arguments(List.of("one", "two"), 12345, false, 2), // Remove existing element with different case (case‑insensitive)
        arguments(List.of("alpha"), "ALPHA", true, 0), // Remove element that leaves the set empty
        arguments(List.of("alpha"), "alpha", true, 0), // Remove element from a set with multiple entries
        arguments(List.of("solo"), "solo", true, 0), // Remove using a CharSequence implementation with same characters
        arguments(List.of("a", "b", "c"), "b", true, 2), // Remove CharSequence implementation that should NOT match a String
        arguments(List.of("charseq"), new StringBuilder("charseq"), false, 1));
    }

    /**
     * Removing an existing String should succeed irrespective of case.
     */
    @Test
    void removeExistingStringCaseInsensitive() {
        // "ONE" is present as "One"
        boolean removed = set.remove("ONE");
        assertTrue(removed, "remove should return true for an existing element (case‑insensitive)");
        assertFalse(set.contains("One"), "Set must no longer contain the removed element");
        assertEquals(4, set.size(), "Size should decrease by one");
    }

    /**
     * Removing a non‑existing element must return false and leave the set unchanged.
     */
    @Test
    void removeNonExistingElement() {
        int originalSize = set.size();
        boolean removed = set.remove("NonExisting");
        assertFalse(removed, "remove should return false when element is absent");
        assertEquals(originalSize, set.size(), "Size must stay unchanged when removal fails");
    }

    /**
     * Removing a non‑String element works like a normal Set.
     */
    @Test
    void removeNonStringElement() {
        assertTrue(set.contains(42), "Pre‑condition: set contains the integer 42");
        boolean removed = set.remove(42);
        assertTrue(removed, "remove should return true for an existing non‑String element");
        assertFalse(set.contains(42), "Element 42 must be removed");
        // After removing one element the size should be 4 (originally 5)
        assertEquals(4, set.size(), "Size should decrease by one");
    }

    /**
     * Removing null should behave consistently with the underlying map implementation.
     */
    @Test
    void removeNullElement() {
        assertTrue(set.contains(null), "Pre‑condition: set contains null");
        boolean removed = set.remove(null);
        assertTrue(removed, "remove should return true when null is present");
        assertFalse(set.contains(null), "Null must be removed from the set");
        // After removing null the size should be 4 (originally 5)
        assertEquals(4, set.size(), "Size should decrease by one after null removal");
    }

    /**
     * Removing the same element twice – second removal must return false.
     */
    @Test
    void removeSameElementTwice() {
        boolean first = set.remove("Two");
        assertTrue(first, "First removal of an existing element must succeed");
        // different case, but element already gone
        boolean second = set.remove("tWo");
        assertFalse(second, "Second removal of the same logical element must fail");
        assertEquals(4, set.size(), "Size should reflect only the first successful removal");
    }

    /**
     * Removing an element that differs only by case from another element does not affect the other.
     */
    @Test
    void removeDoesNotAffectOtherCaseVariants() {
        // Add a second distinct string that only differs by case
        // same logical value as "One", will not be added because case‑insensitive
        set.add("one");
        assertEquals(5, set.size(), "Set size should remain unchanged when adding a case‑duplicate");
        // Remove using a different case
        boolean removed = set.remove("ONE");
        assertTrue(removed, "Removal should succeed for the logical element");
        assertFalse(set.contains("One"));
        assertFalse(set.contains("one"));
        assertEquals(4, set.size(), "Size reflects removal of the logical element only once");
    }

    /**
     * Parameterised test that exercises {@link CaseInsensitiveSet#remove(Object)} for a
     * variety of inputs described in the JSON test cases.
     */
    @ParameterizedTest(name = "[{index}] remove({1}) from {0} → expected:{2}")
    @MethodSource("removalScenarios")
    void removeParameterized(List<Object> initialElements, Object elementToRemove, boolean expectedResult, int expectedSizeAfter) {
        // Build a fresh set with the supplied initial elements.
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        initialElements.forEach(localSet::add);
        int sizeBefore = localSet.size();
        boolean actualResult = localSet.remove(elementToRemove);
        assertEquals(expectedResult, actualResult, () -> "remove(" + elementToRemove + ") should return " + expectedResult);
        assertEquals(expectedSizeAfter, localSet.size(), () -> "Set size after removal should be " + expectedSizeAfter + " (was " + sizeBefore + ")");
    }

    /**
     * Removing an element twice – the second call must return false.
     */
    @Test
    void removeAlreadyRemovedElement() {
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        localSet.add("dup");
        // first removal succeeds
        assertTrue(localSet.remove("dup"), "First removal should succeed");
        // second removal fails because the element is gone
        assertFalse(localSet.remove("dup"), "Second removal must return false");
        assertEquals(0, localSet.size(), "Set must be empty after the successful removal");
    }

    /**
     * Removing a {@link CharSequence} implementation (StringBuilder) does not match a String.
     */
    @Test
    void removeCharSequenceImplementation() {
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        localSet.add("charseq");
        boolean removed = localSet.remove(new StringBuilder("charseq"));
        assertFalse(removed, "StringBuilder should not be considered equal to a String");
        assertTrue(localSet.contains("charseq"), "Original String must still be present");
        assertEquals(1, localSet.size(), "Size must stay unchanged");
    }

    /**
     * The default {@code CaseInsensitiveSet} uses a map that accepts {@code null} keys.
     * Some backing maps (e.g., {@link TreeMap} with {@link String#CASE_INSENSITIVE_ORDER})
     * reject {@code null} keys and throw {@link NullPointerException}.
     *
     * This test replaces the private {@code map} field with such a {@code TreeMap}
     * and verifies that {@code remove(null)} propagates the NPE.
     */
    @Test
    void removeNullWhenUnderlyingMapDisallowsNull() throws Exception {
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        // Replace the internal map with a TreeMap that does not allow null keys.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> treeMap = new TreeMap((Comparator) String.CASE_INSENSITIVE_ORDER);
        mapField.set(localSet, treeMap);
        // The set is currently empty – attempting to remove null must throw NPE.
        assertThrows(NullPointerException.class, () -> localSet.remove(null), "Removing null from a map that disallows null keys should throw NullPointerException");
    }
}
