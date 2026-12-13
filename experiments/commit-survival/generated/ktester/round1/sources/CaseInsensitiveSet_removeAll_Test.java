package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_removeAll_Test {

    /**
     * Instance under test – a fresh set for each test method.
     */
    private CaseInsensitiveSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates an internal CaseInsensitiveMap.
        set = new CaseInsensitiveSet<>();
        // Populate the set with a few values (mixed case) that will be used by the tests.
        set.add("Alpha");
        set.add("Bravo");
        set.add("Charlie");
        set.add("Delta");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference so the next test gets a brand‑new instance.
        set = null;
    }

    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(// Removing both existing elements – should return true
        arguments(Arrays.asList("apple", "banana"), true, "Both elements exist; both should be removed."), // Removing non‑existing elements – should return false
        arguments(Arrays.asList("cherry", "date"), false, "No matching elements; set must stay unchanged."), // Mixed existing & non‑existing – should return true
        arguments(Arrays.asList("apple", "cherry"), true, "One existing element causes a true result."), // Empty collection – should return false
        arguments(Collections.emptyList(), false, "Empty collection must not modify the set."));
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// Null collection argument
        arguments(null, NullPointerException.class, "Passing null as the collection should cause NPE"), // Collection containing a null element – map.remove(null) throws NPE
        arguments(Collections.singletonList(null), NullPointerException.class, "Collection with null element should cause NPE"), // Collection with an incompatible type (Integer) – map.remove(Integer) throws CCE
        arguments(Collections.singletonList(123), ClassCastException.class, "Incompatible element type should cause ClassCastException"));
    }

    @Test
    void removeAll_RemovesExistingElements_ReturnsTrue() {
        // given
        Collection<String> toRemove = Arrays.asList("Alpha", "Bravo");
        // when
        boolean changed = set.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should return true when elements are removed");
        assertFalse(set.contains("Alpha"));
        assertFalse(set.contains("Bravo"));
        assertEquals(2, set.size(), "Set should contain the remaining two elements");
    }

    @Test
    void removeAll_WithNoMatchingElements_ReturnsFalse() {
        // given
        Collection<String> toRemove = Arrays.asList("Echo", "Foxtrot");
        // when
        boolean changed = set.removeAll(toRemove);
        // then
        assertFalse(changed, "removeAll should return false when nothing is removed");
        // original elements must stay untouched
        assertTrue(set.containsAll(Arrays.asList("Alpha", "Bravo", "Charlie", "Delta")));
        assertEquals(4, set.size());
    }

    @Test
    void removeAll_MixedExistingAndNonExisting_ReturnsTrueAndRemovesOnlyExisting() {
        // given
        Collection<String> toRemove = Arrays.asList("Charlie", "Zulu");
        // when
        boolean changed = set.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should return true when at least one element is removed");
        assertFalse(set.contains("Charlie"));
        // non‑existing element has no effect
        assertTrue(set.containsAll(Arrays.asList("Alpha", "Bravo", "Delta")));
        assertEquals(3, set.size());
    }

    @Test
    void removeAll_IsCaseInsensitive_RemovesRegardlessOfCase() {
        // given – the set already contains "Alpha" (capital A)
        // lower‑case
        Collection<String> toRemove = Collections.singletonList("alpha");
        // when
        boolean changed = set.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should be case‑insensitive and remove the element");
        assertFalse(set.contains("Alpha"));
        assertEquals(3, set.size());
    }

    @Test
    void removeAll_EmptyCollection_DoesNotChangeSet_ReturnsFalse() {
        // given
        Collection<String> empty = Collections.emptyList();
        // when
        boolean changed = set.removeAll(empty);
        // then
        assertFalse(changed, "removeAll on an empty collection must return false");
        assertEquals(4, set.size(), "Set size must remain unchanged");
    }

    /**
     * Basic behaviour tests – the set starts with "apple" and "banana".
     */
    @ParameterizedTest(name = "[{index}] removeAll({0}) → expected:{1}")
    @MethodSource("basicBehaviourProvider")
    void removeAll_BasicBehaviour(Collection<String> toRemove, boolean expectedResult, String description) {
        // Arrange – a fresh set containing only apple & banana
        CaseInsensitiveSet<String> localSet = new CaseInsensitiveSet<>();
        localSet.add("apple");
        localSet.add("banana");
        // Act
        boolean changed = localSet.removeAll(toRemove);
        // Assert
        assertEquals(expectedResult, changed, () -> "removeAll should return " + expectedResult + " – " + description);
        // Additional state verification
        if (changed) {
            // At least one element was removed – verify that the set no longer contains the removed ones
            toRemove.forEach(elem -> assertFalse(localSet.contains(elem), "Set must not contain removed element '" + elem + "'"));
        } else {
            // No change – original elements must still be present
            assertTrue(localSet.containsAll(Arrays.asList("apple", "banana")), "Set must remain unchanged when nothing is removed");
        }
    }

    /**
     * Case‑insensitive removal test – the set contains a lower‑case entry,
     * the collection supplies the same word with different case.
     */
    @Test
    void removeAll_CaseInsensitive_RemovesRegardlessOfCase() {
        // Arrange
        CaseInsensitiveSet<String> localSet = new CaseInsensitiveSet<>();
        // lower‑case entry
        localSet.add("apple");
        // Act
        // different case
        boolean changed = localSet.removeAll(Collections.singletonList("Apple"));
        // Assert
        assertTrue(changed, "removeAll should be case‑insensitive and return true");
        assertFalse(localSet.contains("apple"), "Element should be removed irrespective of case");
        assertEquals(0, localSet.size(), "Set should be empty after removal");
    }

    /**
     * Exception scenarios – null collection, collection with null element,
     * and collection with an incompatible type.
     */
    @ParameterizedTest(name = "[{index}] removeAll({0}) throws {1}")
    @MethodSource("exceptionScenarioProvider")
    void removeAll_ExceptionScenarios(Collection<?> toRemove, Class<? extends Throwable> expectedException, String description) {
        // Arrange – a set with a single string entry (the content is irrelevant for the exception)
        CaseInsensitiveSet<String> localSet = new CaseInsensitiveSet<>();
        localSet.add("sample");
        // Act & Assert
        Executable call = () -> localSet.removeAll(toRemove);
        Throwable thrown = assertThrows(expectedException, call, () -> "Expected " + expectedException.getSimpleName() + " – " + description);
        // For NullPointerException we also verify the message is not null (implementation detail)
        if (thrown instanceof NullPointerException) {
            assertNotNull(thrown.getMessage(), "NullPointerException should contain a message indicating the cause");
        }
    }
}
