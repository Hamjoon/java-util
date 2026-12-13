package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class CompactSet_removeAll_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test interference
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set (not strictly required, but keeps the pattern)
        set.clear();
    }

    /**
     * Supplies the arguments for {@link #removeAllParameterizedTest}.
     */
    private static Stream<Arguments> provideRemoveAllCases() {
        return Stream.of(// 1. Empty collection – no change
        Arguments.of("Removing empty collection returns false", List.of("x", "y"), Collections.emptyList(), false), // 2. Collection with present elements – change
        Arguments.of("Removing collection with present elements returns true", List.of("a", "b", "c"), List.of("a", "b"), true), // 3. Collection with only absent elements – no change
        Arguments.of("Removing collection with only absent elements returns false", List.of("a", "b"), List.of("x", "y"), false), // 4. Mixed collection (present, absent, null) – change
        Arguments.of("Mixed collection with present, absent, and null returns true", List.of("a", "c"), Arrays.asList("a", "x", null), true), // 5. Collection containing only null – no change (set does not contain null)
        Arguments.of("Only null in collection when set lacks null returns false", List.of("a", "b"), Collections.singletonList(null), false), // 6. Duplicate elements in collection – change
        Arguments.of("Duplicate elements in collection returns true", List.of("a", "b"), Arrays.asList("a", "a", "b"), true), // 7. Single existing element – change
        Arguments.of("Removing single existing element returns true", List.of("a", "b"), Collections.singletonList("a"), true), // 8. Single non‑existing element – no change
        Arguments.of("Removing single non‑existing element returns false", List.of("b", "c"), Collections.singletonList("a"), false), // 9. Collection exactly matches set – change (set becomes empty)
        Arguments.of("Removing collection that exactly matches set empties set and returns true", List.of("a", "b", "c"), List.of("a", "b", "c"), true), // 10. Different runtime type (Integer) – no change
        Arguments.of("Different runtime type (Integer) not equal to String elements returns false", List.of("1", "2"), List.of(1), false), // 11. Collection with duplicate nulls and a present element – change
        Arguments.of("Collection with duplicate nulls and present element returns true", Arrays.asList(null, "a"), Arrays.asList(null, null, "a", "z"), true));
    }

    @Test
    void removeAllRemovesExistingElementsAndReturnsTrue() {
        // given
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        Collection<String> toRemove = Arrays.asList("beta", "gamma");
        // when
        boolean changed = set.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should return true when elements are removed");
        assertEquals(1, set.size(), "Set should contain only the element that was not removed");
        assertTrue(set.contains("alpha"));
        assertFalse(set.contains("beta"));
        assertFalse(set.contains("gamma"));
    }

    @Test
    void removeAllWithNoMatchingElementsReturnsFalseAndLeavesSetUnchanged() {
        // given
        set.add("one");
        set.add("two");
        Collection<String> toRemove = Arrays.asList("three", "four");
        // when
        boolean changed = set.removeAll(toRemove);
        // then
        assertFalse(changed, "removeAll should return false when nothing is removed");
        assertEquals(2, set.size(), "Set size should remain unchanged");
        assertTrue(set.containsAll(Arrays.asList("one", "two")));
    }

    @Test
    void removeAllWithEmptyCollectionReturnsFalseAndLeavesSetUnchanged() {
        // given
        set.add("x");
        set.add("y");
        Collection<String> empty = Collections.emptyList();
        // when
        boolean changed = set.removeAll(empty);
        // then
        assertFalse(changed, "removeAll should return false for an empty collection");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y")));
    }

    @Test
    void removeAllWithNullCollectionThrowsNullPointerException() {
        // given
        set.add("a");
        set.add("b");
        // when / then
        assertThrows(NullPointerException.class, () -> set.removeAll(null));
    }

    @Test
    void removeAllWorksWithDifferentCollectionTypes() {
        // given
        set.addAll(Arrays.asList("red", "green", "blue"));
        Set<String> hashSet = new HashSet<>(Arrays.asList("green", "yellow"));
        List<String> arrayList = new ArrayList<>(Arrays.asList("blue", "purple"));
        // when
        // should remove "green"
        boolean changedFromSet = set.removeAll(hashSet);
        // should remove "blue"
        boolean changedFromList = set.removeAll(arrayList);
        // then
        assertTrue(changedFromSet, "removeAll should report change when HashSet elements are removed");
        assertTrue(changedFromList, "removeAll should report change when List elements are removed");
        assertEquals(1, set.size());
        assertTrue(set.contains("red"));
        assertFalse(set.contains("green"));
        assertFalse(set.contains("blue"));
        assertFalse(set.contains("yellow"));
        assertFalse(set.contains("purple"));
    }

    /**
     * Parameterized test that drives the majority of removeAll scenarios described
     * in the supplied JSON test matrix. Each argument supplies:
     * <ul>
     *   <li>a textual description (used as the test name)</li>
     *   <li>the initial elements placed into the CompactSet before removal</li>
     *   <li>the collection passed to {@code removeAll}</li>
     *   <li>the expected boolean result (true if the set changed)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideRemoveAllCases")
    void removeAllParameterizedTest(String description, Collection<String> initialElements, Collection<?> toRemove, Boolean expectedResult) {
        // Arrange
        set.addAll(initialElements);
        // Act
        boolean changed = set.removeAll(toRemove);
        // Assert
        assertEquals(expectedResult, changed, () -> "Scenario '" + description + "' expected removeAll to return " + expectedResult);
        // Additional sanity check: when we expect a change, the size must shrink.
        if (expectedResult) {
            assertTrue(set.size() < initialElements.size(), () -> "Scenario '" + description + "' expected the set size to decrease.");
        } else {
            assertEquals(initialElements.size(), set.size(), () -> "Scenario '" + description + "' expected the set size to remain unchanged.");
        }
    }

    @Test
    void removeAllSelfReferenceRemovesAllAndReturnsTrue() {
        // given
        set.addAll(Arrays.asList("a", "b", "c"));
        // when
        // self‑reference
        boolean changed = set.removeAll(set);
        // then
        assertTrue(changed, "removeAll(self) should return true when elements are removed");
        assertTrue(set.isEmpty(), "Set should be empty after removing itself");
    }
}
