package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Collection;
import java.util.Arrays;
import java.util.NavigableSet;
import java.util.List;
import java.util.AbstractSet;
import java.util.Comparator;
import java.util.SortedSet;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Stream;
import java.lang.reflect.Constructor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe extends AbstractSet<E> implements NavigableSet<E> {

    /**
     * Sentinel used to represent a real {@code null} value inside the internal set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying concurrent set that stores elements (or the sentinel).
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * Flag that indicates this instance is a descending view.
     */
    private final boolean descending;

    /**
     * Reference to the original (non‑descending) set – only set for descending views.
     */
//     private final ConcurrentNavigableSetNullSafe<E> original;

    /* -------------------------------------------------------------
     *  Test fixtures
     * ------------------------------------------------------------- */
    private NavigableSet<String> originalSet;

    private NavigableSet<String> descendingSet;

    @BeforeEach
    void setupBeforeEach() {
//         originalSet = new ConcurrentNavigableSetNullSafe<>();
        originalSet.add("apple");
        originalSet.add("banana");
        originalSet.add("cherry");
        originalSet.add(null);
        descendingSet = originalSet.descendingSet();
    }

    @AfterEach
    void teardownAfterEach() {
        originalSet.clear();
        descendingSet.clear();
    }

    private static Stream<List<Integer>> integerListsProvider() {
        return Stream.of(Arrays.asList(1, 2, 3, 4, 5), Arrays.asList(10, 20, 30));
    }

//     private Iterator<E> wrapIterator(Iterator<Object> it) {
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 Object o = it.next();
//                 return o == NULL_SENTINEL ? null : (E) o;
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

    @Test
    void descendingSet_hasSameElementsInReverseOrder() {
        assertEquals(originalSet.size(), descendingSet.size(), "Descending set should have the same size as the original set");
        assertTrue(descendingSet.containsAll(originalSet), "Descending set should contain all elements of the original set");
        Iterator<String> it = descendingSet.iterator();
        assertEquals("cherry", it.next(), "First element of descending iterator");
        assertEquals("banana", it.next(), "Second element of descending iterator");
        assertEquals("apple", it.next(), "Third element of descending iterator");
        assertNull(it.next(), "Last element of descending iterator should be null");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void descendingSet_reflectsChangesMadeToOriginal() {
        originalSet.add("date");
        assertTrue(descendingSet.contains("date"), "Changes made to the original set must be visible in the descending view");
        descendingSet.remove("banana");
        assertFalse(originalSet.contains("banana"), "Changes made to the descending view must be visible in the original set");
    }

    @Test
    void descendingSet_isAlsoConcurrentNavigableSetNullSafe() {
        assertTrue(descendingSet instanceof ConcurrentNavigableSetNullSafe, "descendingSet() must return a ConcurrentNavigableSetNullSafe instance");
    }

//     @Test
//     void descendingSet_ofCustomComparator_isCorrectlyOrdered() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> lengthOrdered = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         lengthOrdered.add("kiwi");
//         lengthOrdered.add("apple");
//         lengthOrdered.add("banana");
//         lengthOrdered.add(null);
//         NavigableSet<String> descending = lengthOrdered.descendingSet();
//         Iterator<String> it = descending.iterator();
//         assertEquals("banana", it.next());
//         assertEquals("apple", it.next());
//         assertEquals("kiwi", it.next());
//         assertNull(it.next());
//         assertFalse(it.hasNext());
//     }

    @Test
    void descendingSet_ofDescendingSetReturnsOriginalSet() {
        NavigableSet<String> doubleDesc = descendingSet.descendingSet();
        assertSame(originalSet, doubleDesc, "Calling descendingSet() on the descending view must return the original set instance");
    }

//     @Test
//     void descendingSet_emptyInternalSet() {
//         NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
//         NavigableSet<Integer> desc = empty.descendingSet();
//         assertNotNull(desc, "descendingSet() must never return null");
//         assertEquals(0, desc.size(), "Descending view of an empty set should have size 0");
//         assertFalse(desc.iterator().hasNext(), "Iterator of empty descending set must have no elements");
//     }

//     @Test
//     void descendingSet_naturalOrderingIteratorReversed() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> desc = src.descendingSet();
//         List<Integer> expected = Arrays.asList(5, 4, 3, 2, 1);
//         List<Integer> actual = new ArrayList<>();
//         desc.forEach(actual::add);
//         assertEquals(expected, actual, "Iterator of descending set should traverse in reverse natural order");
//     }

//     @Test
//     void descendingSet_naturalOrderingFirstLastSwapped() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(10, 20, 30));
//         NavigableSet<Integer> desc = src.descendingSet();
//         assertEquals(src.last(), desc.first(), "first() of descending set must equal last() of original");
//         assertEquals(src.first(), desc.last(), "last() of descending set must equal first() of original");
//     }

//     @Test
//     void descendingSet_customComparatorOrder() {
//         Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
//         NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
//         src.addAll(Arrays.asList("apple", "Banana", "cherry"));
//         NavigableSet<String> desc = src.descendingSet();
//         List<String> expected = Arrays.asList("cherry", "Banana", "apple");
//         List<String> actual = new ArrayList<>();
//         desc.forEach(actual::add);
//         assertEquals(expected, actual, "Descending iterator should follow reversed case‑insensitive order");
//     }

//     @Test
//     void descendingSet_customComparatorReferencePreserved() {
//         Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
//         NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
//         NavigableSet<String> desc = src.descendingSet();
//         assertSame(caseInsensitive, desc.comparator(), "Comparator of descending set must be the same instance supplied to the original wrapper");
//     }

//     @Test
//     void descendingSet_mutationsAreReflectedBothWays() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3));
//         NavigableSet<Integer> desc = src.descendingSet();
//         src.add(10);
//         assertTrue(desc.contains(10), "Element added to original must appear in descending view");
//         desc.add(20);
//         assertTrue(src.contains(20), "Element added to descending view must appear in original set");
//     }

//     @Test
//     void descendingSet_removalReflectedInOriginal() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4));
//         NavigableSet<Integer> desc = src.descendingSet();
//         assertTrue(desc.remove(2), "remove() should return true for existing element");
//         assertFalse(src.contains(2), "Removal via descending view must be reflected in original set");
//     }

//     @Test
//     void descendingSet_addNullIsIgnored() {
//         NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>();
//         src.add("x");
//         NavigableSet<String> desc = src.descendingSet();
//         assertFalse(desc.add(null), "add(null) on descending view must return false");
//         assertEquals(1, desc.size(), "Size must remain unchanged after attempting to add null");
//     }

//     @Test
//     void descendingSet_containsNullIsSafe() {
//         NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>();
//         src.add("y");
//         NavigableSet<String> desc = src.descendingSet();
//         assertFalse(desc.contains(null), "contains(null) on descending view must return false");
//     }

//     @Test
//     void descendingSet_typeAndSizeVerification() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(5, 10, 15));
//         NavigableSet<Integer> desc = src.descendingSet();
//         assertTrue(desc instanceof ConcurrentNavigableSetNullSafe, "descendingSet() must return an instance of ConcurrentNavigableSetNullSafe");
//         assertEquals(src.size(), desc.size(), "Size of descending view must equal size of original set");
//     }

//     @Test
//     void descendingSet_doubleDescendingRestoresOriginalOrder() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> firstDesc = src.descendingSet();
//         NavigableSet<Integer> secondDesc = firstDesc.descendingSet();
//         List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
//         List<Integer> actual = new ArrayList<>();
//         secondDesc.forEach(actual::add);
//         assertEquals(expected, actual, "Iterating twice (descending twice) must yield original order");
//         assertSame(src, secondDesc, "Second descending view should be the original set instance");
//     }

//     @Test
//     void descendingSet_iteratorRemovePropagation() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(10, 20, 30));
//         NavigableSet<Integer> desc = src.descendingSet();
//         Iterator<Integer> it = desc.iterator();
//         while (it.hasNext()) {
//             Integer val = it.next();
//             if (val.equals(20)) {
//                 it.remove();
//                 break;
//             }
//         }
//         assertFalse(src.contains(20), "Element removed via descending iterator must disappear from original");
//         assertEquals(2, desc.size(), "Size of descending view must reflect the removal");
//     }

//     @Test
//     void descendingSet_toArrayOrder() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> desc = src.descendingSet();
//         Object[] arr = desc.toArray();
//         assertArrayEquals(new Object[] { 5, 4, 3, 2, 1 }, arr, "toArray() must return elements in descending order");
//     }

//     @Test
//     void descendingSet_toArrayTypedOrder() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> desc = src.descendingSet();
//         Integer[] target = new Integer[5];
//         Integer[] result = desc.toArray(target);
//         assertArrayEquals(new Integer[] { 5, 4, 3, 2, 1 }, result, "toArray(T[]) must return a correctly typed array in descending order");
//     }

//     @Test
//     void descendingSet_comparatorNullPreservation() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3));
//         NavigableSet<Integer> desc = src.descendingSet();
//         assertNull(desc.comparator(), "When the original wrapper uses natural ordering, comparator() on descending view must return null");
//     }

//     @Test
//     void descendingSet_equalityConsistency() {
//         NavigableSet<String> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList("a", "b", "c"));
//         NavigableSet<String> desc = src.descendingSet();
//         assertTrue(desc.equals(src), "Descending set must be equal to original set according to Set.equals()");
//         assertTrue(src.equals(desc), "Original set must be equal to descending set according to Set.equals()");
//     }

//     @Test
//     void descendingSet_pollFirstReturnsOriginalLast() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> desc = src.descendingSet();
//         Integer polled = desc.pollFirst();
//         assertEquals(5, polled, "pollFirst() on descending view must return original's last element");
//         assertFalse(src.contains(5), "Polled element must be removed from original set as well");
//         assertEquals(4, src.size(), "Original set size must decrease after pollFirst on descending view");
//     }

//     @Test
//     void descendingSet_pollLastReturnsOriginalFirst() {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> desc = src.descendingSet();
//         Integer polled = desc.pollLast();
//         assertEquals(1, polled, "pollLast() on descending view must return original's first element");
//         assertFalse(src.contains(1), "Polled element must be removed from original set as well");
//         assertEquals(4, src.size(), "Original set size must decrease after pollLast on descending view");
//     }

//     @Test
//     void descendingSet_nullInternalSetThrowsNPE() throws Exception {
//         Constructor<ConcurrentNavigableSetNullSafe> ctor = ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor(NavigableSet.class, Comparator.class);
//         ctor.setAccessible(true);
//         ConcurrentNavigableSetNullSafe<Integer> brokenInstance = ctor.newInstance(null, null);
//         assertThrows(NullPointerException.class, brokenInstance::descendingSet, "descendingSet() should throw NullPointerException when internalSet is null");
//     }

//     @ParameterizedTest
//     @MethodSource("integerListsProvider")
//     void descendingSet_parameterizedIteratorReversed(List<Integer> source) {
//         NavigableSet<Integer> src = new ConcurrentNavigableSetNullSafe<>();
//         src.addAll(source);
//         NavigableSet<Integer> desc = src.descendingSet();
//         List<Integer> expected = new ArrayList<>(source);
//         Collections.reverse(expected);
//         List<Integer> actual = new ArrayList<>();
//         desc.forEach(actual::add);
//         assertEquals(expected, actual, "Parameterized test: descending iterator must produce reverse order of the source list");
//     }

    /* -------------------------------------------------------------
     *  Helper – build the comparator that works with the sentinel.
     * ------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <E> Comparator<Object> createInternalComparator(Comparator<? super E> userComp) {
        return (a, b) -> {
            if (a == NULL_SENTINEL && b == NULL_SENTINEL)
                return 0;
            if (a == NULL_SENTINEL)
                return -1;
            if (b == NULL_SENTINEL)
                return 1;
            E ea = (E) a;
            E eb = (E) b;
            if (userComp != null)
                return userComp.compare(ea, eb);
            return ((Comparable<E>) ea).compareTo(eb);
        };
    }

//     @Override
//     public boolean add(E e) {
//         if (e == null) {
//             if (descending)
//                 return false;
//             return internalSet.add(NULL_SENTINEL);
//         }
//         return internalSet.add(e);
//     }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return internalSet.contains(NULL_SENTINEL);
        return internalSet.contains(o);
    }

    @Override
    public boolean remove(Object o) {
        if (o == null)
            return internalSet.remove(NULL_SENTINEL);
        return internalSet.remove(o);
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

    @Override
    public int size() {
        return internalSet.size();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return wrapIterator(descending ? internalSet.descendingIterator() : internalSet.iterator());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return wrapIterator(descending ? internalSet.iterator() : internalSet.descendingIterator());
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return originalComparator;
//     }

//     @Override
//     public E first() {
//         Object o = descending ? internalSet.last() : internalSet.first();
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public E last() {
//         Object o = descending ? internalSet.first() : internalSet.last();
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public E pollFirst() {
//         Object o = descending ? internalSet.pollLast() : internalSet.pollFirst();
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public E pollLast() {
//         Object o = descending ? internalSet.pollFirst() : internalSet.pollLast();
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         if (internalSet == null)
//             throw new NullPointerException("internalSet is null");
//         if (descending)
//             return original;
//         return new ConcurrentNavigableSetNullSafe<>(internalSet, originalComparator, true, this);
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean modified = false;
//         for (E e : c) if (add(e))
//             modified = true;
//         return modified;
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object o : c) if (remove(o))
            modified = true;
        return modified;
    }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean modified = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             if (!c.contains(it.next())) {
//                 it.remove();
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public Object[] toArray() {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (E e : this) arr[i++] = (T) e;
//         if (arr.length > sz)
//             arr[sz] = null;
//         return arr;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (E e : this) arr[i++] = (T) e;
//         if (arr.length > sz)
//             arr[sz] = null;
//         return arr;
//     }

//     @Override
//     public E lower(E e) {
//         Object key = (e == null) ? NULL_SENTINEL : e;
//         Object o = descending ? internalSet.higher(key) : internalSet.lower(key);
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public E floor(E e) {
//         Object key = (e == null) ? NULL_SENTINEL : e;
//         Object o = descending ? internalSet.ceiling(key) : internalSet.floor(key);
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public E ceiling(E e) {
//         Object key = (e == null) ? NULL_SENTINEL : e;
//         Object o = descending ? internalSet.floor(key) : internalSet.ceiling(key);
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public E higher(E e) {
//         Object key = (e == null) ? NULL_SENTINEL : e;
//         Object o = descending ? internalSet.lower(key) : internalSet.higher(key);
//         return o == NULL_SENTINEL ? null : (E) o;
//     }
}