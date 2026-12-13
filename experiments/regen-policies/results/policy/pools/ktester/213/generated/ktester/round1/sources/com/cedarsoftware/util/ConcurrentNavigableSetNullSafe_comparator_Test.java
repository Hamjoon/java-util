package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.Serializable;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_comparator_Test {

    /**
     * Simple POJO used to demonstrate that a lambda comparator for a custom
     * class is preserved unchanged.
     */
    private static final class MyClass {

        final int id;

        MyClass(int id) {
            this.id = id;
        }
    }

    /**
     * Supplies a stream of arguments for {@link #comparatorRetrieval(Comparator, String)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>The comparator instance to be passed to the constructor (or {@code null} for natural ordering).</li>
     *   <li>A short description used as the display name of the parameterized test.</li>
     * </ul>
     */
    private static Stream<Arguments> comparatorProvider() {
        // 1. Natural ordering – comparator is null
        Arguments natural = Arguments.of(null, "Natural ordering (no comparator supplied)");
        // 2. Reverse order comparator for Integer
        Comparator<Integer> reverseInt = Comparator.reverseOrder();
        Arguments reverseIntArg = Arguments.of(reverseInt, "Comparator.reverseOrder() for Integer");
        // 3. Case‑insensitive comparator for String
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        Arguments caseInsensitiveArg = Arguments.of(caseInsensitive, "Case‑insensitive comparator for String");
        // 4. Lambda comparator for a custom class MyClass
        Comparator<MyClass> lambdaMyClass = (a, b) -> Integer.compare(a.id, b.id);
        Arguments lambdaMyClassArg = Arguments.of(lambdaMyClass, "Lambda comparator for MyClass");
        // 5. Serializable comparator for Long (method reference)
        Comparator<Long> serializableLong = Comparator.comparingLong(Long::longValue);
        Arguments serializableLongArg = Arguments.of(serializableLong, "Serializable comparator for Long");
        // 6. Trivial comparator that always returns 0 for String
        Comparator<String> alwaysZero = (a, b) -> 0;
        Arguments alwaysZeroArg = Arguments.of(alwaysZero, "Comparator that always returns 0 for String");
        // 7. Comparator that throws RuntimeException when invoked (should never be invoked)
        Comparator<Double> throwingComparator = (a, b) -> {
            throw new RuntimeException("Comparator should not be called");
        };
        Arguments throwingComparatorArg = Arguments.of(throwingComparator, "Comparator that throws RuntimeException for Double");
        return Stream.of(natural, reverseIntArg, caseInsensitiveArg, lambdaMyClassArg, serializableLongArg, alwaysZeroArg, throwingComparatorArg);
    }

    @Test
    void comparatorReturnedIsTheOneProvidedInConstructor() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // The comparator() method should return exactly the comparator we passed in
        assertSame(lengthComparator, set.comparator(), "comparator() should return the original comparator supplied to the constructor");
    }

    @Test
    void comparatorReturnedIsNullWhenUsingNaturalOrdering() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        // Natural ordering means the internal comparator is null
        assertNull(set.comparator(), "comparator() should return null when the set is created with natural ordering");
    }

    @Test
    void comparatorRemainsConsistentAfterMutations() {
        Comparator<String> reverseComparator = Comparator.reverseOrder();
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(reverseComparator);
        assertSame(reverseComparator, set.comparator(), "Initial comparator must be the one supplied");
        // Perform a few operations that modify the set
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        // Comparator should still be the same instance
        assertSame(reverseComparator, set.comparator(), "Comparator should remain unchanged after add operations");
    }

    @Test
    void comparatorAffectsIterationOrder() {
        // Comparator orders strings by length, null is considered length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertSame(lengthComparator, set.comparator());
        // Add elements in a random order
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("kiwi"));
        assertTrue(set.add("apple"));
        // Verify iteration respects the comparator (ascending length)
        Iterator<String> it = set.iterator();
        assertEquals(null, it.next(), "null (length 0) should be first");
        assertEquals("kiwi", it.next(), "Length 4 element should follow");
        assertEquals("apple", it.next(), "Length 5 element should follow");
        assertEquals("banana", it.next(), "Length 6 element should follow");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    /**
     * Verifies that {@code comparator()} returns exactly the comparator instance supplied
     * to the constructor (or {@code null} when the default constructor is used).
     *
     * @param comparator the comparator passed to the constructor; may be {@code null}
     * @param description a human‑readable description for the test case
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("comparatorProvider")
    @SuppressWarnings("unchecked")
    void comparatorRetrieval(Comparator comparator, String description) {
        // Use raw types to avoid generic‑type mismatch warnings; the set's element type
        // is inferred from the comparator's generic type at runtime.
        NavigableSet<?> set;
        if (comparator == null) {
            // Natural ordering – no comparator supplied
            set = new ConcurrentNavigableSetNullSafe<>();
        } else {
            set = new ConcurrentNavigableSetNullSafe<>(comparator);
        }
        // The comparator() method must return the *exact* instance we gave it.
        assertSame(comparator, set.comparator(), "Comparator retrieval failed for case: " + description);
    }

    /**
     * After a series of typical set operations the stored comparator must remain
     * unchanged. This test uses {@link Comparator#reverseOrder()} for {@link Integer}
     * values, performs adds, removes and contains checks, and finally asserts that
     * the original comparator instance is still returned.
     */
    @Test
    void comparatorRemainsUnchangedAfterSetOperations() {
        Comparator<Integer> reverseInt = Comparator.reverseOrder();
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>(reverseInt);
        // Mutating operations
        assertTrue(set.add(5));
        assertTrue(set.add(1));
        assertTrue(set.add(3));
        assertTrue(set.remove(1));
        assertTrue(set.contains(5));
        // The comparator should still be the original instance
        assertSame(reverseInt, set.comparator(), "Comparator should stay the same after add/remove/contains operations");
    }

    /**
     * Ensures that calling {@code comparator()} never triggers a comparison.
     * The supplied comparator deliberately throws an exception when its {@code compare}
     * method is invoked. The test only constructs the set and calls {@code comparator()},
     * verifying that no exception is thrown.
     */
    @Test
    void comparatorDoesNotTriggerComparisonLogic() {
        Comparator<Double> throwingComparator = (a, b) -> {
            throw new RuntimeException("Comparator should not be invoked");
        };
        NavigableSet<Double> set = new ConcurrentNavigableSetNullSafe<>(throwingComparator);
        // Simply retrieve the comparator – this must NOT cause the lambda to execute.
        assertSame(throwingComparator, set.comparator(), "Comparator() must return the supplied comparator without invoking it");
    }
}
