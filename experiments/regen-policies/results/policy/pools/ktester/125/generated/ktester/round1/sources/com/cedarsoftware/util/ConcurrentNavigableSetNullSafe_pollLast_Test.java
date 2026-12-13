package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_pollLast_Test {

    /**
     * Set used in the tests – created fresh for each test method.
     */
    private ConcurrentNavigableSetNullSafe<String> set;

    /**
     * -----------------------------------------------------------------
     * Helper class used by some tests to adapt a descending view.
     */
    private static final class DescendingSetAdapter<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final ConcurrentNavigableSetNullSafe<E> original;

        DescendingSetAdapter(ConcurrentNavigableSetNullSafe<E> original) {
            this.original = original;
        }

        @Override
        public Iterator<E> iterator() {
            return original.descendingIterator();
        }

        @Override
        public int size() {
            return original.size();
        }

        @Override
        public boolean isEmpty() {
            return original.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return original.contains(o);
        }

        @Override
        public boolean add(E e) {
            return original.add(e);
        }

        @Override
        public void clear() {
            original.clear();
        }

        // The remaining methods delegate to the original set with reversed order.
        @Override
        public E lower(E e) {
            return original.higher(e);
        }

        @Override
        public E floor(E e) {
            return original.ceiling(e);
        }

        @Override
        public E ceiling(E e) {
            return original.floor(e);
        }

        @Override
        public E higher(E e) {
            return original.lower(e);
        }

        @Override
        public E pollFirst() {
            return original.pollLast();
        }

        @Override
        public E pollLast() {
            return original.pollFirst();
        }

        @Override
        public E first() {
            return original.last();
        }

        @Override
        public E last() {
            return original.first();
        }

        @Override
        public Comparator<? super E> comparator() {
            return Collections.reverseOrder(original.comparator());
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return original;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return original.iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return original.tailSet(toElement, !toInclusive).headSet(fromElement, !fromInclusive);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return original.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return original.headSet(fromElement, inclusive);
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a failing test does not affect the next one.
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Supplies arguments for {@link #pollLast_behavior(String, List, String)}.
     */
    private static Stream<Arguments> pollLastBehaviorProvider() {
        return Stream.of(
                // Empty set → null
                Arguments.of("Empty set returns null", Collections.emptyList(), null),
                // Single non‑null element → that element
                Arguments.of("Single element 'apple' is returned", List.of("apple"), "apple"),
                // Single null element → null
                Arguments.of("Set containing only null returns null", List.of((String) null), null),
                // Multiple elements – natural ordering, highest is 'orange'
                Arguments.of("Multiple elements return the greatest according to natural order",
                        List.of("banana", "orange", "lemon"), "orange")
        );
    }

    @Test
    void pollLast_NaturalOrder_WithNullElement() {
        // Arrange – natural ordering, null is considered the greatest element.
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // Act
        String last = set.pollLast();
        // Assert
        assertNull(last, "pollLast should return the null sentinel as the greatest element");
        assertEquals(3, set.size(), "Size should be reduced after polling");
        assertFalse(set.contains(null), "Set must no longer contain null");
        // Verify remaining ordering (iterator should not see null)
        var it = set.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void pollLast_WithCustomComparator() {
        // Arrange – comparator based on string length (null treated as length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        // Act
        String last = set.pollLast();
        // Assert – longest element should be returned
        assertEquals("banana", last);
        assertEquals(3, set.size());
        assertFalse(set.contains("banana"));
        // Verify ordering after removal
        var it = set.iterator();
        // null (length 0)
        assertNull(it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 5
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void pollLast_EmptySet_ReturnsNull() {
        // Act
        String result = set.pollLast();
        // Assert
        assertNull(result, "pollLast on an empty set must return null");
        assertTrue(set.isEmpty(), "Set should remain empty");
    }

    @Test
    void pollLast_MultipleCalls_ProgressivelyRemovesElements() {
        // Arrange
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        // null is greatest
        assertTrue(set.add(null));
        // First poll – should return null
        assertNull(set.pollLast());
        assertEquals(3, set.size());
        // Second poll – should return "c"
        assertEquals("c", set.pollLast());
        assertEquals(2, set.size());
        // Third poll – should return "b"
        assertEquals("b", set.pollLast());
        assertEquals(1, set.size());
        // Fourth poll – should return "a"
        assertEquals("a", set.pollLast());
        assertTrue(set.isEmpty());
        // Fifth poll – empty again, returns null
        assertNull(set.pollLast());
    }

    /**
     * Parameterized test covering the four “behavior” cases described in the JSON spec.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("pollLastBehaviorProvider")
    void pollLast_behavior(String description, List<String> elementsToAdd, String expected) {
        // Arrange – add the supplied elements (null values are allowed)
        for (String e : elementsToAdd) {
            assertTrue(set.add(e), "add should succeed for element: " + e);
        }
        // Act
        String result = set.pollLast();
        // Assert – verify the returned value and the state of the set
        assertEquals(expected, result, description);
        if (expected == null) {
            // When null is expected, it must have been removed from the set
            assertFalse(set.contains(null), "Set must no longer contain null after pollLast");
        } else {
            // The returned element must have been removed
            assertFalse(set.contains(expected), "Set must no longer contain the polled element");
        }
        // Size must be reduced by one (unless the set was empty)
        int expectedSize = elementsToAdd.isEmpty() ? 0 : elementsToAdd.size() - 1;
        assertEquals(expectedSize, set.size(), "Size after pollLast");
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the private
     * {@code internalSet} field is forcibly set to {@code null}.
     */
    @Test
    void pollLast_exception_nullInternalSet() throws Exception {
        // Arrange – use reflection to null out the internalSet field
        var internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        // force NPE on next access
        internalSetField.set(set, null);
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> set.pollLast(),
                "Calling pollLast() when internalSet is null should throw NullPointerException");
    }

    /**
     * Verifies that a {@link ClassCastException} is thrown when the underlying
     * {@code internalSet} contains an element of an incompatible type.
     *
     * The test bypasses the public {@code add} method and inserts an {@code Integer}
     * directly into the internal set via reflection.
     */
    @Test
    void pollLast_exception_incompatibleElementType() throws Exception {
        // Arrange – obtain the internal set and insert an Integer
        var internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> internal = (NavigableSet<Object>) internalSetField.get(set);
        // incompatible with String generic type
        internal.add(42);
        // Act & Assert – pollLast should attempt to cast 42 to String and fail
        assertThrows(ClassCastException.class,
                () -> set.pollLast(),
                "pollLast() should throw ClassCastException when an incompatible element is retrieved");
    }
}