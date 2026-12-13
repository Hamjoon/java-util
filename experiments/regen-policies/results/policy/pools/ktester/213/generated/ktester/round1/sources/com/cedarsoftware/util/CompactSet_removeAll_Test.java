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
class CompactSet_removeAll_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test case
        set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test (good practice, though not strictly required)
        set.clear();
    }

    /**
     * Provides test data for the "elements are removed (returns true)" group.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a collection to pass to {@code removeAll}</li>
     *   <li>the expected remaining elements after removal</li>
     * </ul>
     */
    private static Stream<Arguments> removalScenarios() {
        return Stream.of(// Removing two existing elements "a" and "c"
        Arguments.of(Arrays.asList("a", "c"), Set.of("b")), // Removing a single existing element "a"
        Arguments.of(Collections.singletonList("a"), Set.of("b", "c")));
    }

    @Test
    void removeAll_RemovesExistingElements_ReturnsTrue() {
        Collection<String> toRemove = Arrays.asList("alpha", "gamma");
        boolean changed = set.removeAll(toRemove);
        assertTrue(changed, "removeAll should return true when elements are removed");
        assertEquals(1, set.size(), "Only one element should remain");
        assertTrue(set.contains("beta"));
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains("gamma"));
    }

    @Test
    void removeAll_NoMatchingElements_ReturnsFalse() {
        Collection<String> toRemove = Arrays.asList("delta", "epsilon");
        boolean changed = set.removeAll(toRemove);
        assertFalse(changed, "removeAll should return false when nothing is removed");
        assertEquals(3, set.size(), "Set size should be unchanged");
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta", "gamma")));
    }

    @Test
    void removeAll_ContainsNull_IgnoresNullAndRemovesOthers() {
        Collection<String> toRemove = Arrays.asList(null, "beta");
        boolean changed = set.removeAll(toRemove);
        assertTrue(changed, "removeAll should return true because 'beta' is removed");
        assertEquals(2, set.size());
        assertFalse(set.contains("beta"));
        assertTrue(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    void removeAll_EmptyCollection_ReturnsFalse() {
        Collection<String> empty = Collections.emptyList();
        boolean changed = set.removeAll(empty);
        assertFalse(changed, "removeAll should return false for an empty collection");
        assertEquals(3, set.size());
    }

    @Test
    void removeAll_WholeSet_RemovesAllElements() {
        Collection<String> toRemove = new ArrayList<>(set);
        boolean changed = set.removeAll(toRemove);
        assertTrue(changed, "removeAll should return true when the whole set is removed");
        assertTrue(set.isEmpty(), "Set should be empty after removing all its elements");
    }

    @Test
    void removeAll_NullArgument_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.removeAll(null), "removeAll should throw NullPointerException when the argument is null");
    }

    @ParameterizedTest(name = "removeAll removes {0} → remaining {1}")
    @MethodSource("removalScenarios")
    void removeAll_RemovesElements_ReturnsTrue(Collection<String> toRemove, Set<String> expectedRemaining) {
        // Arrange: create a dedicated set with elements a, b, c
        CompactSet<String> localSet = new CompactSet<>();
        localSet.add("a");
        localSet.add("b");
        localSet.add("c");
        // Act
        boolean changed = localSet.removeAll(toRemove);
        // Assert
        assertTrue(changed, "removeAll should return true when at least one element is removed");
        assertEquals(expectedRemaining.size(), localSet.size(), "Set size should match the expected remaining elements");
        assertTrue(localSet.containsAll(expectedRemaining), "Set should contain exactly the expected remaining elements");
        // Ensure no unexpected elements remain
        expectedRemaining.forEach(e -> assertTrue(localSet.contains(e)));
    }

    @Test
    void removeAll_NullCollection_ThrowsNullPointerException() {
        // The method should delegate to the underlying keySet, which does not accept null.
        assertThrows(NullPointerException.class, () -> set.removeAll(null), "removeAll should throw NullPointerException when the collection argument is null");
    }

    @Test
    void removeAll_CollectionContainsNull_ThrowsNullPointerException() {
        // According to the specification, CompactSet does not permit null keys.
        // Passing a collection that includes null should cause the underlying
        // map.keySet().removeAll to throw NullPointerException.
        Collection<String> collectionWithNull = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> set.removeAll(collectionWithNull), "removeAll should throw NullPointerException when the collection contains a null element");
    }
}
