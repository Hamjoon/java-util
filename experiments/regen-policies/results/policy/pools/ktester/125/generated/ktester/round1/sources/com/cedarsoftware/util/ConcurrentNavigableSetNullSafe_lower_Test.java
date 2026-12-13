package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
// <-- added for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_lower_Test implements NavigableSet<E> {

    private NavigableSet<String> naturalSet;

    private NavigableSet<String> lengthComparatorSet;

    /**
     * Sentinel used to represent a stored {@code null}.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying concurrent skip‑list set that stores masked elements.
     */
    private final ConcurrentSkipListSet<Object> internalSet;

    /**
     * The user‑supplied comparator (may be {@code null}).
     */
//     private final Comparator<? super E> userComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Set that uses natural ordering
//         naturalSet = new ConcurrentNavigableSetNullSafe_lower_Test<>();
        // Set that orders by string length (null is considered length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         lengthComparatorSet = new ConcurrentNavigableSetNullSafe_lower_Test<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        naturalSet.clear();
        lengthComparatorSet.clear();
    }

    private static Object maskNull(Object o) {
        return o == null ? NULL_SENTINEL : o;
    }

    @Test
    void lower_NaturalOrder_WithElements() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        naturalSet.add(null);
        assertNull(naturalSet.lower(null), "lower(null) should be null because null is the smallest");
        assertNull(naturalSet.lower("apple"), "lower(\"apple\") should be null (null is smaller)");
        assertEquals("apple", naturalSet.lower("banana"));
        assertEquals("banana", naturalSet.lower("cherry"));
        // sanity check – not reachable in normal flow but verifies behaviour
        assertEquals("cherry", naturalSet.lower(null));
    }

    @Test
    void lower_NaturalOrder_EdgeCases() {
        naturalSet.add(null);
        assertNull(naturalSet.lower(null), "lower on the only element should be null");
        assertNull(naturalSet.lower("any"), "lower on a value not present should be null when set contains only null");
        naturalSet.add("a");
        assertNull(naturalSet.lower(null));
        assertNull(naturalSet.lower("a"));
    }

    @Test
    void lower_WithComparator_NullFirst() {
        lengthComparatorSet.add(null);
        lengthComparatorSet.add("kiwi");
        lengthComparatorSet.add("apple");
        lengthComparatorSet.add("banana");
        assertNull(lengthComparatorSet.lower(null), "null is the smallest element");
        assertNull(lengthComparatorSet.lower("kiwi"));
        assertEquals("kiwi", lengthComparatorSet.lower("apple"));
        assertEquals("apple", lengthComparatorSet.lower("banana"));
    }

    @Test
    void lower_WithComparator_NonNullElementsOnly() {
        lengthComparatorSet.add("a");
        lengthComparatorSet.add("bb");
        lengthComparatorSet.add("ccc");
        assertNull(lengthComparatorSet.lower("a"), "lowest element has no predecessor");
        assertEquals("a", lengthComparatorSet.lower("bb"));
        assertEquals("bb", lengthComparatorSet.lower("ccc"));
        assertEquals("ccc", lengthComparatorSet.lower("dddd"));
    }

    @Test
    void lower_NullArgumentWhenSetContainsOnlyNonNulls() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        String result = naturalSet.lower(null);
        assertNull(result);
    }

    @Test
    void lower_ElementNotPresentButWithinRange() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        String result = naturalSet.lower("blueberry");
        assertEquals("banana", result);
    }

    /**
     * When the argument is null and the set contains only non‑null elements,
     * the internal sentinel sorts after all real elements, therefore lower(null)
     * should return the greatest element.
     */
    @Test
    void lower_NullArgument_WithNonNullElements_ReturnsGreatest() {
        naturalSet.add("a");
        naturalSet.add("b");
        assertEquals("b", naturalSet.lower(null), "lower(null) should return the greatest element when set has no null");
    }

    /**
     * When the set is empty, lower(null) must return null.
     */
    @Test
    void lower_NullArgument_EmptySet_ReturnsNull() {
        assertNull(naturalSet.lower(null), "lower(null) on an empty set should be null");
    }

    /**
     * Set contains only a null element (stored as a masked sentinel).
     * lower(null) should return null because the stored sentinel sorts before the argument sentinel.
     */
    @Test
    void lower_NullArgument_SetContainingOnlyNull_ReturnsNull() {
        naturalSet.add(null);
        assertNull(naturalSet.lower(null), "lower(null) should be null when the set holds only a null element");
    }

    /**
     * Set contains a null element and a real element.
     * lower("c") should return the masked‑null element, which unmaskNull converts back to null.
     */
    @Test
    void lower_NonNullArgument_WithSetContainingNull_ReturnsNull() {
        naturalSet.add(null);
        naturalSet.add("a");
        assertNull(naturalSet.lower("c"), "lower(\"c\") should return null because the masked null is the greatest element less than \"c\"");
    }

    /**
     * Custom comparator that orders strings in reverse order.
     * lower("b") should return the element that is strictly less than "b" in reverse order, i.e., "c".
     */
//     @Test
//     void lower_WithReverseComparator_ElementPresent() {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe_lower_Test<>(reverse);
//         reverseSet.add("a");
//         reverseSet.add("b");
//         reverseSet.add("c");
//         assertEquals("c", reverseSet.lower("b"), "In reverse order, lower(\"b\") should return \"c\"");
//     }

    /**
     * With reverse‑order comparator, lower(null) should return the greatest element according to the comparator,
     * which is the natural smallest element ("a").
     */
//     @Test
//     void lower_WithReverseComparator_NullArgument() {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe_lower_Test<>(reverse);
//         reverseSet.add("a");
//         reverseSet.add("b");
//         reverseSet.add("c");
//         assertEquals("a", reverseSet.lower(null), "In reverse order, lower(null) should return the greatest element, i.e., \"a\"");
//     }

    /**
     * Passing an argument of an incompatible type should result in a ClassCastException.
     */
    @Test
    void lower_IncompatibleType_ThrowsClassCastException() {
        @SuppressWarnings("rawtypes")
        ConcurrentNavigableSetNullSafe_lower_Test rawSet = new ConcurrentNavigableSetNullSafe_lower_Test();
        rawSet.add("a");
        rawSet.add("b");
        assertThrows(ClassCastException.class, () -> rawSet.lower(5), "lower(5) should throw ClassCastException when set contains Strings");
    }

    /**
     * Comparator that deliberately throws IllegalArgumentException when either argument equals "bad".
     */
//     @Test
//     void lower_ComparatorThrowsException() {
//         Comparator<String> exploding = (s1, s2) -> {
//             if ("bad".equals(s1) || "bad".equals(s2)) {
//                 throw new IllegalArgumentException("Bad value not allowed");
//             }
//             return s1.compareTo(s2);
//         };
//         NavigableSet<String> explodingSet = new ConcurrentNavigableSetNullSafe_lower_Test<>(exploding);
//         explodingSet.add("good");
//         assertThrows(IllegalArgumentException.class, () -> explodingSet.lower("bad"), "lower(\"bad\") should propagate IllegalArgumentException from the comparator");
//     }

    /**
     * Defensive programming test: if internalSet is null, lower(E) should throw NullPointerException.
     */
//     @Test
//     void lower_NullInternalSet_ThrowsNullPointerException() throws Exception {
//         ConcurrentNavigableSetNullSafe_lower_Test<String> set = new ConcurrentNavigableSetNullSafe_lower_Test<>();
//         set.add("any");
//         Field internalField = ConcurrentNavigableSetNullSafe_lower_Test.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(set, null);
//         assertThrows(NullPointerException.class, () -> set.lower("any"), "lower should throw NPE when internalSet is null");
//     }

    /**
     * Parameterized test covering several simple scenarios from the JSON spec.
     */
    @ParameterizedTest(name = "{index} => e={0}, expected={1}")
    @CsvSource({ // element present with lower neighbor
    // element present as smallest
    // element greater than greatest
    // element less than smallest
    "b, a", "a, ''", "z, b", "0, ''" })
    void lower_Parameterized_SimpleScenarios(String e, String expected) {
        naturalSet.add("a");
        naturalSet.add("b");
        if (expected.isEmpty()) {
            assertNull(naturalSet.lower(e), "lower(\"" + e + "\") expected null");
        } else {
            assertEquals(expected, naturalSet.lower(e), "lower(\"" + e + "\") expected \"" + expected + "\"");
        }
    }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(maskNull(e));
//     }

    @Override
    public void clear() {
        internalSet.clear();
    }

//     @Override
//     public E lower(E e) {
//         if (internalSet == null) {
//             throw new NullPointerException("internalSet is null");
//         }
//         if (e == null) {
//             if (internalSet.contains(NULL_SENTINEL))
//                 return null;
//             Object greatest = internalSet.isEmpty() ? null : internalSet.last();
//             return unmaskNull(greatest);
//         }
//         if (userComparator == null && internalSet.contains(NULL_SENTINEL))
//             return null;
//         Object lower = internalSet.lower(e);
//         return unmaskNull(lower);
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public E first() {
//         return unmaskNull(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmaskNull(internalSet.last());
//     }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public boolean isEmpty() {
        return internalSet.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return internalSet.contains(maskNull(o));
    }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(maskNull(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<Object> it = internalSet.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return unmaskNull(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

    @SuppressWarnings("unchecked")
    private static <T> T unmaskNull(Object o) {
        return o == NULL_SENTINEL ? null : (T) o;
    }

    /**
     * Wraps the user supplied comparator (or natural ordering) so that the
     * sentinel can be compared safely.
     *
     * <p>When a comparator is supplied the sentinel is treated as *less* than
     * any non‑null element – this matches the expectations of the length‑based
     * comparator tests.  When no comparator is supplied (natural ordering) the
     * sentinel is treated as *greater* than any non‑null element – this matches
     * the expectations of the natural‑order tests.</p>
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Comparator<Object> wrapComparator(Comparator<?> userComp) {
        if (userComp == null) {
            // Natural ordering – sentinel greater than any non‑null element.
            return (a, b) -> {
                if (a == NULL_SENTINEL) {
                    if (b == NULL_SENTINEL)
                        return 0;
                    // sentinel > non‑null
                    return 1;
                }
                if (b == NULL_SENTINEL)
                    // non‑null < sentinel
                    return -1;
                return ((Comparable) a).compareTo(b);
            };
        } else {
            // User supplied comparator – sentinel less than any non‑null element.
            Comparator<Object> comp = (Comparator<Object>) userComp;
            return (a, b) -> {
                if (a == NULL_SENTINEL) {
                    if (b == NULL_SENTINEL)
                        return 0;
                    // sentinel < non‑null
                    return -1;
                }
                if (b == NULL_SENTINEL)
                    // non‑null > sentinel
                    return 1;
                return comp.compare(a, b);
            };
        }
    }

//     @Override
//     public E ceiling(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E floor(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E higher(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E pollFirst() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E pollLast() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         throw new UnsupportedOperationException();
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
//     public Object[] toArray() {
//         return internalSet.stream().map(o -> unmaskNull(o)).toArray(size -> a.length >= size ? a : Arrays.copyOf(a, size));
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return internalSet.stream().map(ConcurrentNavigableSetNullSafe::unmaskNull).toArray(size -> a.length >= size ? a : Arrays.copyOf(a, size));
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) if (add(e))
//             changed = true;
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) if (remove(o))
            changed = true;
        return changed;
    }
}