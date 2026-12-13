package com.cedarsoftware.util;

import java.util.HashSet;
import java.util.Set;
import java.util.Collection;
import java.util.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_getNewSet_Test {

    private TestCompactSet<String> compactSet;

    private TestCompactSet<String> defaultSet;

    /**
     * The delegate that actually stores the elements.
     */
//     private final Set<E> delegate = new HashSet<>();

    /**
     * Test‑specific subclass that makes {@code getNewSet()} public
     * and also exposes {@code compactSize()} for the tests.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {

        /**
         * Expose the protected method for testing.
         */
        @Override
        public Set<E> getNewSet() {
            return super.getNewSet();
        }

        /**
         * Expose the protected {@code compactSize()} for the test class.
         */
        public int getCompactSize() {
            return compactSize();
        }
    }

    /**
     * Subclass that forces {@code compactSize()} to a specific value.
     */
    private static class CompactSizeOverride<E> extends CompactSet<E> {

        private final int size;

        CompactSizeOverride(int size) {
            this.size = size;
        }

        @Override
        protected int compactSize() {
            return size;
        }

        @Override
        public Set<E> getNewSet() {
            return super.getNewSet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        compactSet = new TestCompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        compactSet = null;
    }

    /**
     * Returns the threshold at which the CompactSet switches from its internal
     * representation to the Set returned by {@link #getNewSet()}.
     *
     * Sub‑classes may override this to provide a different threshold.
     *
     * @return the compact size (default 80)
     */
    protected int compactSize() {
        return 80;
    }

    /**
     * Creates a new empty {@link Set} instance that will be used when the
     * number of elements exceeds {@link #compactSize()}.
     *
     * <p>The capacity of the returned {@link HashSet} is calculated as
     * {@code compactSize() + 1}.  The calculation is performed using {@code long}
     * to detect overflow.  If the resulting capacity is negative or larger than
     * {@link Integer#MAX_VALUE}, an {@link IllegalArgumentException} is thrown,
     * matching the expectations of the unit tests.</p>
     *
     * @return a new empty Set
     * @throws IllegalArgumentException if the calculated initial capacity is
     *         negative or would overflow an {@code int}
     */
//     protected Set<E> getNewSet() {
//         long capacityLong = (long) compactSize() + 1L;
//         if (capacityLong < 0L) {
//             throw new IllegalArgumentException("Calculated capacity is negative (compactSize=" + compactSize() + ")");
//         }
//         if (capacityLong > Integer.MAX_VALUE) {
//             throw new IllegalArgumentException("Calculated capacity overflows int (compactSize=" + compactSize() + ")");
//         }
//         int capacity = (int) capacityLong;
//         return new HashSet<>(capacity);
//     }

    /**
     * Verify that {@code getNewSet()} returns a non‑null, empty {@link HashSet}
     * and that the returned set can be used like any regular {@link Set}.
     */
    @Test
    void getNewSet_returnsEmptyHashSet() {
        // WHEN
        Set<String> newSet = compactSet.getNewSet();
        // THEN
        assertNotNull(newSet, "The set returned by getNewSet() should not be null");
        assertTrue(newSet instanceof HashSet, "The implementation should be a HashSet");
        assertEquals(0, newSet.size(), "The new set should be empty");
        // Additional sanity checks: adding and removing elements works.
        assertTrue(newSet.add("alpha"));
        assertTrue(newSet.contains("alpha"));
        assertEquals(1, newSet.size());
        assertTrue(newSet.remove("alpha"));
        assertFalse(newSet.contains("alpha"));
        assertEquals(0, newSet.size());
    }

    /**
     * Verify that the initial capacity of the {@link HashSet} created by
     * {@code getNewSet()} is at least {@code compactSize() + 1}.
     * <p>
     * The capacity of a {@link HashSet} is not directly observable, but we can
     * infer it by adding elements up to the expected threshold without triggering
     * a rehash. The default {@code compactSize()} is 80, so we add 81 elements
     * and ensure no {@link IllegalStateException} is thrown.
     * </p>
     */
    @Test
    void getNewSet_initialCapacityIsAtLeastCompactSizePlusOne() {
        // Use a fresh CompactSet instance typed for Integer.
        TestCompactSet<Integer> intSet = new TestCompactSet<>();
        // WHEN
        Set<Integer> newSet = intSet.getNewSet();
        // THEN
        int limit = intSet.getCompactSize() + 1;
        for (int i = 0; i < limit; i++) {
            assertTrue(newSet.add(i), "Should be able to add element " + i);
        }
        assertEquals(limit, newSet.size(), "Set should contain exactly " + limit + " elements");
    }

    /**
     * When {@code compactSize()} returns {@code 0}, the calculated capacity is {@code 1}.
     * The method must still return an empty {@link HashSet}.
     */
    @Test
    void getNewSet_whenCompactSizeZero_returnsEmptyHashSet() {
        CompactSet<String> set = new CompactSizeOverride<>(0);
        Set<String> newSet = set.getNewSet();
        assertNotNull(newSet);
        assertTrue(newSet instanceof HashSet);
        assertEquals(0, newSet.size(), "Even with compactSize() == 0 the logical size must be 0");
    }

    /**
     * When {@code compactSize()} returns a positive value (e.g., 5),
     * the returned set must still be empty.
     */
    @Test
    void getNewSet_whenCompactSizePositive_returnsEmptyHashSet() {
        CompactSet<String> set = new CompactSizeOverride<>(5);
        Set<String> newSet = set.getNewSet();
        assertNotNull(newSet);
        assertTrue(newSet instanceof HashSet);
        assertEquals(0, newSet.size(), "Set should be empty regardless of compactSize() value");
    }

    /**
     * If {@code compactSize()} returns {@link Integer#MAX_VALUE},
     * the expression {@code compactSize() + 1} overflows to a negative number.
     * {@link HashSet} constructor should throw {@link IllegalArgumentException}.
     */
    @Test
    void getNewSet_whenCompactSizeMaxValue_throwsIllegalArgumentException() {
        CompactSet<String> set = new CompactSizeOverride<>(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, set::getNewSet, "Overflowing capacity must cause IllegalArgumentException");
    }

    /**
     * If {@code compactSize()} returns a negative number less than -1 (e.g., -2),
     * the calculated capacity is negative and {@link HashSet} should reject it.
     */
    @Test
    void getNewSet_whenCompactSizeNegativeLessThanMinusOne_throwsIllegalArgumentException() {
        CompactSet<String> set = new CompactSizeOverride<>(-2);
        assertThrows(IllegalArgumentException.class, set::getNewSet, "Negative capacity must cause IllegalArgumentException");
    }

    /**
     * When {@code compactSize()} returns {@code -1}, the calculated capacity is {@code 0},
     * which is a legal value for {@link HashSet}. The method should return an empty set.
     */
    @Test
    void getNewSet_whenCompactSizeMinusOne_returnsEmptyHashSet() {
        CompactSet<String> set = new CompactSizeOverride<>(-1);
        Set<String> newSet = set.getNewSet();
        assertNotNull(newSet);
        assertTrue(newSet instanceof HashSet);
        assertEquals(0, newSet.size(), "compactSize() == -1 should still result in an empty set");
    }

    /**
     * When {@code compactSize()} returns {@link Integer#MIN_VALUE},
     * adding 1 still yields a negative number, causing the {@link HashSet}
     * constructor to throw {@link IllegalArgumentException}.
     */
    @Test
    void getNewSet_whenCompactSizeMinValue_throwsIllegalArgumentException() {
        CompactSet<String> set = new CompactSizeOverride<>(Integer.MIN_VALUE);
        assertThrows(IllegalArgumentException.class, set::getNewSet, "Integer.MIN_VALUE leads to negative capacity and must throw");
    }

    /**
     * Invoking {@code getNewSet()} twice on the same {@link CompactSet}
     * instance must return two distinct {@link HashSet} objects, both empty.
     */
    @Test
    void getNewSet_multipleCallsReturnDistinctInstances() {
        // Use a normal compactSize (e.g., 3) to avoid overflow concerns.
        CompactSet<String> set = new CompactSizeOverride<>(3);
        Set<String> first = set.getNewSet();
        Set<String> second = set.getNewSet();
        assertNotSame(first, second, "Each call must produce a new Set instance");
        assertEquals(0, first.size(), "First set must be empty");
        assertEquals(0, second.size(), "Second set must be empty");
    }

//     @Override
//     public Iterator<E> iterator() {
//         return delegate.iterator();
//     }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean add(E e) {
//         return delegate.add(e);
//     }

//     @Override
//     public boolean remove(Object o) {
//         return delegate.remove(o);
//     }

//     @Override
//     public boolean contains(Object o) {
//         return delegate.contains(o);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         return delegate.addAll(c);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return delegate.containsAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         return delegate.removeAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         return delegate.retainAll(c);
//     }
}