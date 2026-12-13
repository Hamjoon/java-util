package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_comparator_Test {

    private NavigableSet<String> defaultSet;

    private NavigableSet<String> customSet;

    private Comparator<String> lengthComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – natural ordering, comparator should be null.
        defaultSet = new ConcurrentNavigableSetNullSafe<>();
        // Comparator that orders strings by length (null is treated as length 0).
        lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        // Constructor with a custom comparator.
        customSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination.
        if (defaultSet != null) {
            defaultSet.clear();
        }
        if (customSet != null) {
            customSet.clear();
        }
    }

    /**
     * Supplies the arguments for {@link #testComparatorRetrieval}.
     */
    private static Stream<Arguments> comparatorRetrievalProvider() {
        Comparator<Integer> intNatural = Comparator.naturalOrder();
        Comparator<String> stringReverse = Comparator.reverseOrder();
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (a < 0 || b < 0) {
                throw new IllegalArgumentException("Negative values not allowed");
            }
            return Integer.compare(a, b);
        };
        return Stream.of(Arguments.of("null comparator (natural ordering)", null, null), Arguments.of("Integer natural order comparator", intNatural, "same instance as provided"), Arguments.of("String reverse order comparator", stringReverse, "same instance as provided"), Arguments.of("Comparator that throws on negative values", throwingComparator, "same instance as provided"));
    }

    /**
     * Supplies the arguments for {@link #testComparatorIdentityAfterMutations}.
     */
    private static Stream<Arguments> comparatorIdentityAfterMutationProvider() {
        Comparator<Integer> intNatural = Comparator.naturalOrder();
        Comparator<String> stringReverse = Comparator.reverseOrder();
        return Stream.of(Arguments.of("Integer natural order comparator", intNatural), Arguments.of("String reverse order comparator", stringReverse));
    }

    @Test
    void testComparatorReturnsNullForDefaultConstructor() {
        assertNull(defaultSet.comparator(), "Comparator returned by default constructor should be null (natural ordering).");
    }

    @Test
    void testComparatorReturnsProvidedComparator() {
        assertSame(lengthComparator, customSet.comparator(), "Comparator returned should be the same instance that was supplied to the constructor.");
    }

    @Test
    void testOrderingWithCustomComparator() {
        // Add elements in a non‑sorted order.
        // length 4
        assertTrue(customSet.add("kiwi"));
        // length 5
        assertTrue(customSet.add("apple"));
        // length 6
        assertTrue(customSet.add("banana"));
        // length 0
        assertTrue(customSet.add(null));
        // Verify iteration follows the length‑based ordering (null first).
        Iterator<String> it = customSet.iterator();
        assertEquals(null, it.next(), "Null (length 0) should be first.");
        assertEquals("kiwi", it.next(), "Shortest non‑null string should follow.");
        assertEquals("apple", it.next(), "Next shortest string should follow.");
        assertEquals("banana", it.next(), "Longest string should be last.");
        assertFalse(it.hasNext(), "No more elements should be present.");
    }

    @Test
    void testOrderingWithDefaultComparator() {
        // Natural ordering (lexicographic) – null is considered greater than any non‑null value.
        assertTrue(defaultSet.add("banana"));
        assertTrue(defaultSet.add("apple"));
        assertTrue(defaultSet.add(null));
        assertTrue(defaultSet.add("cherry"));
        Iterator<String> it = defaultSet.iterator();
        assertEquals("apple", it.next(), "Natural order: 'apple' first.");
        assertEquals("banana", it.next(), "Natural order: 'banana' second.");
        assertEquals("cherry", it.next(), "Natural order: 'cherry' third.");
        assertEquals(null, it.next(), "Null should be the last element in natural order.");
        assertFalse(it.hasNext(), "No more elements should be present.");
    }

    /**
     * Verifies that {@code comparator()} returns exactly the instance supplied
     * to the constructor (or {@code null} when no comparator is given).
     */
    @ParameterizedTest(name = "[{index}] Comparator Retrieval – {0}")
    @MethodSource("comparatorRetrievalProvider")
    void testComparatorRetrieval(String description, Comparator<?> suppliedComparator, Object expected) {
        // Create a set with the supplied comparator (generic type is erased for the test).
        @SuppressWarnings({ "unchecked", "rawtypes" })
        NavigableSet<Object> set = (suppliedComparator == null) ? new ConcurrentNavigableSetNullSafe<>() : // Cast the comparator to the appropriate generic type; the cast is safe for the test's purpose.
        new ConcurrentNavigableSetNullSafe((Comparator) suppliedComparator);
        if (expected == null) {
            assertNull(set.comparator(), "Expected comparator() to return null for " + description);
        } else {
            assertSame(suppliedComparator, set.comparator(), "Comparator instance should be identical for " + description);
        }
    }

    /**
     * Ensures that the comparator reference remains stable after mutating the set
     * (adding, removing, or clearing elements).
     */
    @ParameterizedTest(name = "[{index}] Comparator Identity After Mutations – {0}")
    @MethodSource("comparatorIdentityAfterMutationProvider")
    void testComparatorIdentityAfterMutations(String description, Comparator<?> suppliedComparator) {
        // Create a set with the supplied comparator.
        @SuppressWarnings({ "unchecked", "rawtypes" })
        NavigableSet<Object> set = new ConcurrentNavigableSetNullSafe((Comparator) suppliedComparator);
        // Perform a series of mutations.
        for (int i = 0; i < 5; i++) {
            set.add(i);
        }
        set.remove(2);
        // clear after some operations
        set.clear();
        // The comparator reference must still be the original instance.
        assertSame(suppliedComparator, set.comparator(), "Comparator instance should remain unchanged after mutations for " + description);
    }
}
