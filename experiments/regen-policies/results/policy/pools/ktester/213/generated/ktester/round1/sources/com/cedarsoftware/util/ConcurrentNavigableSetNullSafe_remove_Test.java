package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class ConcurrentNavigableSetNullSafe_remove_Test {

    private NavigableSet<String> set;

    /**
     * Simple wrapper that implements {@link Comparable} based on a key.
     */
    private static final class Wrapper implements Comparable<Wrapper> {

        private final String key;

        Wrapper(String key) {
            this.key = key;
        }

        @Override
        public int compareTo(Wrapper o) {
            return this.key.compareTo(o.key);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Wrapper && Objects.equals(key, ((Wrapper) obj).key);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for a fresh set.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test contamination.
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> provideExistingNonNullElement() {
        return Stream.of(Arguments.of("Remove existing non‑null element", "apple", true));
    }

    private static Stream<Arguments> provideNonExistingNonNullElement() {
        return Stream.of(Arguments.of("Remove non‑existing non‑null element", "banana", false));
    }

    private static Stream<Arguments> provideExistingNullElement() {
        return Stream.of(Arguments.of("Remove existing null element", null, true));
    }

    private static Stream<Arguments> provideNullWhenNotPresent() {
        return Stream.of(Arguments.of("Remove null when not present", null, false));
    }

    private static Stream<Arguments> provideRemoveFromEmptySet() {
        return Stream.of(Arguments.of("Remove from empty set – non‑null element", "nothing", false), Arguments.of("Remove from empty set – null element", null, false));
    }

    private static Stream<Arguments> provideRemoveWithEqualButDistinctString() {
        return Stream.of(Arguments.of("Remove with equal but distinct String instance", "apple", true));
    }

    @Test
    void removeExistingElement() {
        // Arrange
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        // Act
        boolean removedApple = set.remove("apple");
        boolean removedNull = set.remove(null);
        // Assert
        assertTrue(removedApple, "remove should return true for an existing element");
        assertTrue(removedNull, "remove should return true for an existing null element");
        assertEquals(1, set.size(), "Set should contain only the remaining element");
        assertFalse(set.contains("apple"));
        assertFalse(set.contains(null));
        assertTrue(set.contains("banana"));
    }

    @Test
    void removeNonExistingElement() {
        // Arrange
        assertTrue(set.add("apple"));
        assertEquals(1, set.size());
        // Act
        // not present
        boolean result = set.remove("banana");
        // Assert
        assertFalse(result, "remove should return false when element is absent");
        assertEquals(1, set.size(), "Set size must remain unchanged");
        assertTrue(set.contains("apple"));
    }

    @Test
    void removeFromEmptySet() {
        // Act
        boolean result = set.remove("anything");
        // Assert
        assertFalse(result, "remove on an empty set must return false");
        assertTrue(set.isEmpty(), "Set should still be empty");
    }

    @Test
    void removeMultipleElementsSequentially() {
        // Arrange
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        assertEquals(4, set.size());
        // Act & Assert – remove in different order
        assertTrue(set.remove(null), "Removing null should succeed");
        assertEquals(3, set.size());
        assertTrue(set.remove("cherry"), "Removing 'cherry' should succeed");
        assertEquals(2, set.size());
        assertTrue(set.remove("apple"), "Removing 'apple' should succeed");
        assertEquals(1, set.size());
        // Remaining element should be "banana"
        Iterator<String> it = set.iterator();
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void removeWithComparatorConstructor() {
        // Arrange – a set that orders strings by length, allowing null
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(set.add("kiwi"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertEquals(4, set.size());
        // Act – remove a middle element according to natural order (not comparator order)
        assertTrue(set.remove("apple"));
        assertEquals(3, set.size());
        // Assert – iterator reflects comparator ordering after removal
        Iterator<String> it = set.iterator();
        // length 0
        assertEquals(null, it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 6
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("provideExistingNonNullElement")
    void removeExistingNonNullElement(String description, Object element, boolean expected) {
        // Arrange
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        // Act
        boolean result = set.remove(element);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("provideNonExistingNonNullElement")
    void removeNonExistingNonNullElement(String description, Object element, boolean expected) {
        // Arrange
        assertTrue(set.add("apple"));
        assertEquals(1, set.size());
        // Act
        boolean result = set.remove(element);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("provideExistingNullElement")
    void removeExistingNullElement(String description, Object element, boolean expected) {
        // Arrange
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        // Act
        boolean result = set.remove(element);
        // Assert
        assertEquals(expected, result, description);
        assertTrue(set.isEmpty(), "Set should be empty after removing the sole null element");
    }

    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("provideNullWhenNotPresent")
    void removeNullWhenNotPresent(String description, Object element, boolean expected) {
        // Arrange – set without null
        assertTrue(set.add("apple"));
        assertEquals(1, set.size());
        // Act
        boolean result = set.remove(element);
        // Assert
        assertEquals(expected, result, description);
        assertEquals(1, set.size(), "Set size must remain unchanged");
    }

    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("provideRemoveWithEqualButDistinctString")
    void removeWithEqualButDistinctString(String description, Object element, boolean expected) {
        // Arrange
        assertTrue(set.add("apple"));
        assertEquals(1, set.size());
        // Act
        // distinct instance
        boolean result = set.remove(new String("apple"));
        // Assert
        assertEquals(expected, result, description);
        assertTrue(set.isEmpty(), "Set should be empty after removal");
    }

    @Test
    void removeWithIncompatibleTypeThrowsClassCastException() {
        // The set is typed as String, but we pass an Integer.
        assertTrue(set.add("apple"));
        assertEquals(1, set.size());
        // The cast (E) inside remove should fail and propagate a ClassCastException.
        assertThrows(ClassCastException.class, () -> set.remove(12345), "Removing an incompatible type should throw ClassCastException");
    }

    @Test
    void removeSoleNonNullElementAndVerifyEmptiness() {
        // Arrange – a set with a single element
        assertTrue(set.add("singleton"));
        assertEquals(1, set.size());
        // Act
        boolean removed = set.remove("singleton");
        // Assert
        assertTrue(removed, "Removal of the sole element must return true");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
    }

    @Test
    void removeSoleNullElementAndVerifyEmptiness() {
        // Arrange – a set with a single null element
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        // Act
        boolean removed = set.remove(null);
        // Assert
        assertTrue(removed, "Removal of the sole null element must return true");
        assertTrue(set.isEmpty(), "Set should be empty after removing the null element");
    }

    @Test
    void removeAfterClearElementNoLongerPresent() {
        // Arrange
        assertTrue(set.add("cleared"));
        assertEquals(1, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        // Act
        boolean removed = set.remove("cleared");
        // Assert
        assertFalse(removed, "Removing after clear should return false");
    }

    @Test
    void removeWithSubclassElement_NumberSet() {
        // Set of Number (allows Integer, Double, etc.)
        NavigableSet<Number> numberSet = new ConcurrentNavigableSetNullSafe<>();
        // Integer is a subclass of Number
        assertTrue(numberSet.add(42));
        assertEquals(1, numberSet.size());
        // Removing using the exact Integer instance (subclass) should succeed
        assertTrue(numberSet.remove(42), "Removing Integer from Number set should return true");
        assertTrue(numberSet.isEmpty(), "Set should be empty after removal");
    }

    @Test
    void removeWithCustomComparableWrapper() {
        // Arrange – a set of Wrapper objects
        NavigableSet<Wrapper> wrapperSet = new ConcurrentNavigableSetNullSafe<>();
        Wrapper w1 = new Wrapper("key");
        assertTrue(wrapperSet.add(w1));
        assertEquals(1, wrapperSet.size());
        // Act – remove a distinct instance with the same key
        Wrapper w2 = new Wrapper("key");
        boolean removed = wrapperSet.remove(w2);
        // Assert
        assertTrue(removed, "Removal of an equal Wrapper should succeed");
        assertTrue(wrapperSet.isEmpty(), "Set should be empty after removal");
    }

    @Test
    void removeWithComparatorTypeMismatchThrowsClassCastException() {
        // Set backed by natural order (Comparable) but we insert Integer.
        NavigableSet<Object> objSet = new ConcurrentNavigableSetNullSafe<>();
        // Integer implements Comparable<Integer>
        assertTrue(objSet.add(1));
        assertEquals(1, objSet.size());
        // Attempt to remove a String – internal comparator cannot compare String with Integer.
        assertThrows(ClassCastException.class, () -> objSet.remove("abc"), "Removing a String from a set containing Integers should throw ClassCastException");
    }
}
