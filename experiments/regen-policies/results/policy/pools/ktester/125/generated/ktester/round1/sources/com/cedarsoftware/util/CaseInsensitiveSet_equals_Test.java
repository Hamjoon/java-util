package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_equals_Test {

    /**
     * A set used in most tests – contains three case‑insensitive strings.
     */
    private Set<Object> baseSet;

    /**
     * A second set that can be mutated per test.
     */
    private Set<Object> otherSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise both sets with the same elements before each test.
        baseSet = new CaseInsensitiveSet<>();
        baseSet.add("One");
        baseSet.add("Two");
        baseSet.add("Three");
        otherSet = new CaseInsensitiveSet<>(baseSet);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        baseSet = null;
        otherSet = null;
    }

    static Stream<Arguments> differentTypeProvider() {
        return Stream.of(Arguments.of("I am not a set"), Arguments.of(new ArrayList<>()));
    }

    static Stream<Arguments> emptySetProvider() {
        return Stream.of(// new java.util.HashSet<>()
        Arguments.of(new HashSet<>()), // java.util.Collections.emptySet()
        Arguments.of(Collections.emptySet()));
    }

    static Stream<Arguments> differentSizeProvider() {
        return Stream.of(// size 2 > baseSet size 3? actually 2 < 3, still mismatch
        Arguments.of(Set.of("a", "b")), // empty set
        Arguments.of(Set.of()));
    }

    static Stream<Arguments> caseInsensitiveProvider() {
        return Stream.of(// java.util.Set.of("Apple", "Banana")
        Arguments.of(Set.of("Apple", "Banana")), // new java.util.TreeSet<>(java.util.List.of("BANANA", "APPLE"))
        Arguments.of(new TreeSet<>(List.of("BANANA", "APPLE"))));
    }

    static Stream<Arguments> nullElementProvider() {
        return Stream.of(// other set also contains a single null element → true
        Arguments.of(Set.of((String) null), true), // other set contains a non‑null element → false
        Arguments.of(Set.of("value"), false));
    }

    @Test
    void equalsSameInstance() {
        assertTrue(baseSet.equals(baseSet), "A set must be equal to itself");
    }

    @Test
    void equalsNullIsFalse() {
        assertFalse(baseSet.equals(null), "A set must not be equal to null");
    }

    @Test
    void equalsDifferentTypeIsFalse() {
        assertFalse(baseSet.equals("not a set"), "A set must not be equal to an object of another type");
    }

    @Test
    void equalsIdenticalContent() {
        assertTrue(baseSet.equals(otherSet), "Two sets with identical content should be equal");
    }

    @Test
    void equalsIgnoresStringCase() {
        otherSet.remove("Two");
        // different case, same logical element
        otherSet.add("tWo");
        assertTrue(baseSet.equals(otherSet), "String case differences must be ignored in equality");
    }

    @Test
    void equalsFailsWhenSizeDiffers() {
        // now size 2 vs 3
        otherSet.remove("Three");
        assertFalse(baseSet.equals(otherSet), "Sets of different size must not be equal");
    }

    @Test
    void equalsFailsWhenDifferentElementPresent() {
        otherSet.remove("Two");
        // different element, same size
        otherSet.add("Too");
        assertFalse(baseSet.equals(otherSet), "Sets with different elements must not be equal even if sizes match");
    }

    @Test
    void equalsWorksWithMixedTypes() {
        // add a non‑String element to both sets
        baseSet.add(42);
        otherSet.add(42);
        assertTrue(baseSet.equals(otherSet), "Mixed (String + non‑String) elements must be compared correctly");
    }

    @Test
    void equalsRespectsBackingMapOrderingWhenComparedToPlainSet() {
        // Create a plain HashSet with the same logical elements
        Set<Object> plain = new HashSet<>(Arrays.asList("One", "Two", "Three"));
        // Equality should be true regardless of internal ordering of the backing map
        assertTrue(baseSet.equals(plain), "Equality must be based on logical content, not map ordering");
    }

    @Test
    void equalsWithCustomBackingMapPreservesInsertionOrderForIterationButNotForEquality() {
        // Use a LinkedHashMap backing map to preserve insertion order
        Set<String> orderedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        // Add elements in a specific order
        orderedSet.addAll(Arrays.asList("b", "a", "c"));
        // A normal set with the same elements but different insertion order
        Set<String> other = new CaseInsensitiveSet<>(Arrays.asList("a", "b", "c"));
        // Equality should be true – order does not affect Set equality
        assertTrue(orderedSet.equals(other), "Set equality must ignore insertion order");
    }

    /**
     * Group: Self Equality
     */
    @Test
    void equalsSelfEquality() {
        assertTrue(baseSet.equals(baseSet), "The method should return true when the argument is the same instance as the object on which equals is invoked (other == this).");
    }

    /**
     * Group: Null Argument
     */
    @Test
    void equalsNullArgument() {
        assertFalse(baseSet.equals(null), "equals should return false when the argument is null because it is not an instance of Set.");
    }

    /**
     * Group: Different Type
     */
    @ParameterizedTest(name = "{index}: other = {0}")
    @MethodSource("differentTypeProvider")
    void equalsDifferentType(Object other) {
        assertFalse(baseSet.equals(other), "equals should return false when the argument is not a Set (e.g., a String or a List).");
    }

    /**
     * Group: Empty Set Equality
     */
    @ParameterizedTest(name = "{index}: other = {0}")
    @MethodSource("emptySetProvider")
    void equalsEmptySet(Object other) {
        // baseSet is NOT empty – we need an empty CaseInsensitiveSet for this group
        Set<Object> emptyBase = new CaseInsensitiveSet<>();
        assertTrue(emptyBase.equals(other), "Two empty sets are equal – both have size 0 and containAll returns true.");
    }

    /**
     * Group: Different Size
     */
    @ParameterizedTest(name = "{index}: other = {0}")
    @MethodSource("differentSizeProvider")
    void equalsDifferentSize(Set<Object> other) {
        // baseSet has three elements; other has a different size
        assertFalse(baseSet.equals(other), "Size mismatch should cause equals to return false.");
    }

    /**
     * Group: Same Size Different Elements
     */
    @Test
    void equalsSameSizeDifferentElements() {
        // size 2, baseSet size 3 -> need same size, adjust baseSet
        Set<Object> other = Set.of("x", "y");
        // Adjust baseSet to size 2 for this specific test
        baseSet.clear();
        baseSet.add("One");
        baseSet.add("Two");
        assertFalse(baseSet.equals(other), "Both sets have the same size but contain different elements; containsAll returns false.");
    }

    /**
     * Group: Same Elements – Case Insensitive
     */
    @ParameterizedTest(name = "{index}: other = {0}")
    @MethodSource("caseInsensitiveProvider")
    void equalsCaseInsensitive(Set<Object> other) {
        // Prepare baseSet with lower‑case strings
        baseSet.clear();
        baseSet.add("apple");
        baseSet.add("banana");
        assertTrue(baseSet.equals(other), "Equality must be case‑insensitive for String elements.");
    }

    /**
     * Group: Null Element Equality
     */
    @ParameterizedTest(name = "{index}: other = {0}")
    @MethodSource("nullElementProvider")
    void equalsNullElement(Set<Object> other, boolean expected) {
        // baseSet will contain a single null element
        baseSet.clear();
        baseSet.add(null);
        assertEquals(expected, baseSet.equals(other), "Null element handling should match expectations.");
    }

    /**
     * Group: Different Generic Types but Same Elements
     */
    @Test
    void equalsDifferentGenericTypesSameElements() {
        // baseSet has a single string element
        baseSet.clear();
        baseSet.add("test");
        // other is declared as Set<Object> but holds the same value
        Set<Object> other = Set.of((Object) "test");
        assertTrue(baseSet.equals(other), "Equality should succeed regardless of the generic type of the other Set.");
    }
}
