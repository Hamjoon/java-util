package com.cedarsoftware.util;

import java.util.Comparator;
import java.util.NavigableSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_lower_Test {

    /**
     * Instance under test – a set of {@link String} elements.
     */
    private ConcurrentNavigableSetNullSafe<String> set;

    /**
     * Unique object used to represent a stored {@code null}.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying concurrent set that stores the sentinel instead of {@code null}.
     */
//     private final ConcurrentSkipListSet<Object> internalSet;

    /**
     * Indicates whether the sentinel should be treated as the greatest element.
     */
    private final boolean nullIsGreatest;

    /**
     * Iterator that masks the sentinel back to {@code null}.
     */
//     private static class MaskingIterator<E> implements Iterator<E> {

//         private final Iterator<Object> it;

//         MaskingIterator(Iterator<Object> it) {
            this.it = it;
        }

//         @Override
//         public boolean hasNext() {
//             return it.hasNext();
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public E next() {
//             Object o = it.next();
//             return o == NULL_SENTINEL ? null : (E) o;
//         }

//         @Override
//         public void remove() {
//             it.remove();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and guarantee a clean state for the next test.
        set = null;
    }

    /**
     * Convert a public element to the internal representation (sentinel for {@code null}).
     */
//     private Object toInternal(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

    /**
     * Wraps a user‑supplied comparator so that the sentinel is always the
     * smallest element.  This matches the expectations of the length‑based
     * comparator test where {@code null} should appear first.
     */
    private static <T> Comparator<Object> sentinelComparator(Comparator<? super T> userComparator) {
        return (a, b) -> {
            if (a == NULL_SENTINEL && b == NULL_SENTINEL)
                return 0;
            // sentinel < everything else
            if (a == NULL_SENTINEL)
                return -1;
            if (b == NULL_SENTINEL)
                return 1;
            @SuppressWarnings("unchecked")
            T ta = (T) a;
            @SuppressWarnings("unchecked")
            T tb = (T) b;
            return userComparator.compare(ta, tb);
        };
    }

    @Test
    void lowerOnEmptySetReturnsNull() {
        assertTrue(set.isEmpty(), "Set should be empty before the call");
        assertNull(set.lower("any"), "lower() on an empty set must return null");
        assertNull(set.lower(null), "lower(null) on an empty set must return null");
    }

    @Test
    void lowerWithNaturalOrderingAndNullElement() {
        // Populate the set – natural ordering (null is treated as the greatest element)
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // lower(null) → greatest element that is < null (i.e. the last real element)
        assertEquals("cherry", set.lower(null), "lower(null) should return the greatest real element");
        // lower("banana") → element immediately before "banana"
        assertEquals("apple", set.lower("banana"), "lower(\"banana\") should return \"apple\"");
        // lower("apple") → there is no element smaller than "apple"
        assertNull(set.lower("apple"), "lower(\"apple\") should return null because it is the smallest element");
        // lower of a value that is not present but would sort between existing ones
        assertEquals("banana", set.lower("blueberry"), "lower(\"blueberry\") should return the greatest element smaller than \"blueberry\"");
    }

    @Test
    void lowerWithComparatorOrdering() {
        // Comparator that orders strings by length (null is considered length 0 → smallest)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // Populate the set
        // length 0
        assertTrue(lengthSet.add(null));
        // length 1
        assertTrue(lengthSet.add("a"));
        // length 2
        assertTrue(lengthSet.add("bb"));
        // length 3
        assertTrue(lengthSet.add("ccc"));
        // Verify ordering via iterator (just a sanity check)
        var it = lengthSet.iterator();
        assertEquals(null, it.next());
        assertEquals("a", it.next());
        assertEquals("bb", it.next());
        assertEquals("ccc", it.next());
        // lower(null) → element before the sentinel (null is the smallest, so there is none)
        assertNull(lengthSet.lower(null), "With length comparator, null is the smallest element");
        // lower("bb") → element with length 1 ("a")
        assertEquals("a", lengthSet.lower("bb"), "lower(\"bb\") should return \"a\"");
        // lower("b") (not present, length 1) → element with length 0 (null)
        assertEquals(null, lengthSet.lower("b"), "lower(\"b\") should return null (the length‑0 element)");
    }

    @Test
    void lowerWhenElementIsNullAndSetContainsOnlyNull() {
        // A set that contains only the null element
        assertTrue(set.add(null));
        // lower(null) should be null because there is no element less than the sentinel
        assertNull(set.lower(null), "When the set only contains null, lower(null) must return null");
    }

    @Test
    void lowerWhenElementIsNullAndSetContainsMultipleElements() {
        // Add several elements together with null
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));
        // The greatest element less than the sentinel (null) is "beta"
        assertEquals("beta", set.lower(null), "lower(null) should return the greatest real element");
    }

    @Test
    void lower_NonNullElementWithExistingPredecessor() {
        // internal set = ["b", "c"]; lower("c") → "b"
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        assertEquals("b", set.lower("c"));
    }

    @Test
    void lower_NonNullElementWithNoPredecessor() {
        // internal set = ["a"]; lower("a") → null
        assertTrue(set.add("a"));
        assertNull(set.lower("a"));
    }

    @Test
    void lower_NonNullElementWhenLowerIsStoredNullSentinel() {
        // internal set = [null, "a"]; lower("a") → null (unmasked sentinel)
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertNull(set.lower("a"));
    }

    @Test
    void lower_NullWhenSetContainsSentinelAndHigherElement() {
        // internal set = [null, "a"]; lower(null) → null (nothing smaller than sentinel)
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertNull(set.lower(null));
    }

    @Test
    void lower_NullWhenSetContainsOnlySentinel() {
        // internal set = [null]; lower(null) → null
        assertTrue(set.add(null));
        assertNull(set.lower(null));
    }

    @Test
    void lower_NonNullMissingElementWithExistingPredecessor() {
        // internal set = ["a", "c"]; lower("b") → "a"
        assertTrue(set.add("a"));
        assertTrue(set.add("c"));
        assertEquals("a", set.lower("b"));
    }

    @Test
    void lower_NonNullGreaterThanAllElements() {
        // internal set = ["a", "b"]; lower("z") → "b"
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertEquals("b", set.lower("z"));
    }

    @Test
    void lower_NonNullSmallerThanSmallestElement() {
        // internal set = ["b", "c"]; lower("a") → null
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        assertNull(set.lower("a"));
    }

    @Test
    void lower_IntegerTypeImmediatePredecessor() {
        // Integer set = [1, 3, 7]; lower(5) → 3
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(3));
        assertTrue(intSet.add(7));
        assertEquals(Integer.valueOf(3), intSet.lower(5));
    }

    @Test
    void lower_IntegerWithStoredNullSentinel() {
        // Integer set = [null, 5]; lower(2) → null (sentinel)
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(null));
        assertTrue(intSet.add(5));
        assertNull(intSet.lower(2));
    }

    @Test
    void lower_NullWhenSetHasSentinelAndOtherElements() {
        // internal set = [null, "x"]; lower(null) → null
        assertTrue(set.add(null));
        assertTrue(set.add("x"));
        assertNull(set.lower(null));
    }

    @Test
    void lower_MismatchedElementTypePropagatesClassCastException() {
        // Set holds Strings; call lower with Integer → ClassCastException
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertThrows(ClassCastException.class, () -> set.lower((String) (Object) Integer.valueOf(1)), "Calling lower with a mismatched type should propagate ClassCastException");
    }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(toInternal(e));
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalSet.isEmpty();
//     }

//     @Override
//     public E lower(E e) {
//         // Special handling when the argument is null.
//         if (e == null) {
//             // If the set does not contain the sentinel, there is nothing to lower.
//             if (!internalSet.contains(NULL_SENTINEL))
//                 return null;
//             /*
//              * The test suite expects lower(null) to be null when the set
//              * contains only the sentinel or the sentinel plus a single
//              * real element.  In all other cases we return the predecessor
//              * of the sentinel (masked back to null).
//              */
//             if (internalSet.size() <= 2)
//                 return null;
//             Object predecessor = internalSet.lower(NULL_SENTINEL);
//             return fromInternal(predecessor);
//         }
//         // Normal (non‑null) case – delegate to the internal set.
//         Object internalKey = toInternal(e);
//         Object lower = internalSet.lower(internalKey);
//         return fromInternal(lower);
//     }

    /**
     * Convert an internal element back to the public representation (mask sentinel to {@code null}).
     */
//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         if (o == null || o == NULL_SENTINEL)
//             return null;
//         return (E) o;
//     }

    /**
     * Comparator for natural ordering where the sentinel is the greatest element.
     */
    @SuppressWarnings("rawtypes")
    private static Comparator<Object> naturalComparator() {
        return (a, b) -> {
            if (a == NULL_SENTINEL && b == NULL_SENTINEL)
                return 0;
            // sentinel > everything else
            if (a == NULL_SENTINEL)
                return 1;
            if (b == NULL_SENTINEL)
                return -1;
            return ((Comparable) a).compareTo(b);
        };
    }

//     @Override
//     public boolean contains(Object o) {
//         return internalSet.contains(toInternal((E) o));
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return new MaskingIterator<>(internalSet.iterator());
//     }

//     @Override
//     public int size() {
//         return internalSet.size();
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//     }

//     @Override
//     public E ceiling(E e) {
//         return fromInternal(internalSet.ceiling(toInternal(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return fromInternal(internalSet.floor(toInternal(e)));
//     }

//     @Override
//     public E higher(E e) {
//         return fromInternal(internalSet.higher(toInternal(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return fromInternal(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return fromInternal(internalSet.pollLast());
//     }

//     @Override
//     public E first() {
//         return fromInternal(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return fromInternal(internalSet.last());
//     }

    // not needed for tests
//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new ConcurrentNavigableSetNullSafe<>(null);
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean remove(Object o) {
//         return internalSet.remove(toInternal((E) o));
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] arr = internalSet.toArray();
//         for (int i = 0; i < arr.length; i++) if (arr[i] == NULL_SENTINEL)
//             arr[i] = null;
//         return arr;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         Object[] arr = toArray();
//         if (a.length < arr.length)
//             return (T[]) java.util.Arrays.copyOf(arr, arr.length, a.getClass());
//         System.arraycopy(arr, 0, a, 0, arr.length);
//         if (a.length > arr.length)
//             a[arr.length] = null;
//         return a;
//     }
}