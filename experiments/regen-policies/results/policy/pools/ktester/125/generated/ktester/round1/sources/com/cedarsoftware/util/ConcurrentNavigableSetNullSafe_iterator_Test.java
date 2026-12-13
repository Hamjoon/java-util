package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_iterator_Test extends AbstractSet<E> implements NavigableSet<E> {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentNavigableSetNullSafe<String> set;

    /**
     * Sentinel object used to mask a real {@code null} value.
     */
    private static final Object NULL_SENTINEL = new NullSentinel();

    /**
     * The underlying concurrent navigable set that stores masked values.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * The comparator supplied by the user (may be {@code null} for natural order).
     */
//     private final Comparator<? super E> userComparator;

    /**
     * Sentinel that participates in natural ordering via its {@code toString()}.
     */
    private static final class NullSentinel implements Comparable<Object> {

        @Override
        public int compareTo(Object o) {
            if (o == this)
                return 0;
            String s1 = "null";
            String s2 = (o == null) ? "null" : o.toString();
            return s1.compareTo(s2);
        }

        @Override
        public String toString() {
            return "null";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Masks a real {@code null} with the sentinel object.
     */
//     private Object mask(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

    /**
     * Verify that the iterator returns elements in natural order and correctly
     * unmasks a {@code null} element.
     */
    @Test
    void iterator_NaturalOrder_WithNull() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        Iterator<String> it = set.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
        assertEquals(4, set.size());
        assertTrue(set.contains(null));
    }

    /**
     * Verify iterator order when a custom comparator is supplied.
     */
    @Test
    void iterator_WithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(set.add("kiwi"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        Iterator<String> it = set.iterator();
        assertNull(it.next());
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Verify that {@code Iterator.remove()} removes the element from the underlying set.
     */
    @Test
    void iterator_RemoveElements() {
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        Iterator<String> it = set.iterator();
        assertEquals("alpha", it.next());
        it.remove();
        while (it.hasNext()) {
            String next = it.next();
            if (next == null) {
                it.remove();
                break;
            }
        }
        assertEquals(1, set.size());
        assertTrue(set.contains("beta"));
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains(null));
    }

    /**
     * Verify iterator behavior on an empty set.
     */
    @Test
    void iterator_EmptySet() {
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iterator_SingleElementTraversal() {
        assertTrue(set.add("alpha"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iterator_MultipleElementsOrderedTraversal() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList("apple", "banana", "cherry"), collected);
    }

    @Test
    void iterator_NullElementHandling() {
        assertTrue(set.add("first"));
        assertTrue(set.add(null));
        assertTrue(set.add("third"));
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertNull(it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_RemoveBeforeNext_IllegalStateException() {
        Iterator<String> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iterator_WeakConsistency_WithConcurrentAdditions() {
        assertTrue(set.add("alpha"));
        Iterator<String> it = set.iterator();
        assertTrue(set.add("beta"));
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        if (it.hasNext()) {
            assertEquals("beta", it.next());
        }
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_RemoveMultipleElements() {
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add("three"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    void iterator_WithReverseComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        Iterator<String> it = set.iterator();
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_AfterClearOperation() {
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        Iterator<String> it = set.iterator();
        set.clear();
        List<String> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertTrue(snapshot.containsAll(Arrays.asList("x", "y")));
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    void iterator_TypeSafety_WithIntegerElements() {
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        assertTrue(intSet.add(3));
        Iterator<Integer> it = intSet.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), collected);
    }

    @Test
    void iterator_BehaviorAfterExternalRemoval() {
        assertTrue(set.add("m"));
        assertTrue(set.add("n"));
        Iterator<String> it = set.iterator();
        assertTrue(set.remove("m"));
        assertTrue(it.hasNext());
        assertEquals("n", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_TypeMismatchException_UsingReflection() throws Exception {
        ConcurrentNavigableSetNullSafe<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> internal = (NavigableSet<Object>) internalSetField.get(stringSet);
        internal.add(42);
        Iterator<String> it = stringSet.iterator();
        assertThrows(ClassCastException.class, it::next);
    }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(mask(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return internalSet.remove(mask(e));
//     }

//     @Override
//     public boolean contains(Object o) {
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return internalSet.contains(mask(e));
//     }

    @Override
    public void clear() {
        internalSet.clear();
    }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public boolean isEmpty() {
        return internalSet.isEmpty();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internalSet.iterator();
// 
//             private Object lastReturned = null;
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 Object o = it.next();
//                 lastReturned = o;
//                 return unmask(o);
//             }
// 
//             @Override
//             public void remove() {
//                 if (lastReturned == null) {
//                     throw new IllegalStateException();
//                 }
//                 it.remove();
//                 lastReturned = null;
//             }
//         };
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public E lower(E e) {
//         return unmask(internalSet.lower(mask(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return unmask(internalSet.floor(mask(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         return unmask(internalSet.ceiling(mask(e)));
//     }

//     @Override
//     public E higher(E e) {
//         return unmask(internalSet.higher(mask(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return unmask(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmask(internalSet.pollLast());
//     }

//     @Override
//     public E first() {
//         return unmask(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmask(internalSet.last());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internalSet.descendingIterator();
// 
//             private Object lastReturned = null;
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 Object o = it.next();
//                 lastReturned = o;
//                 return unmask(o);
//             }
// 
//             @Override
//             public void remove() {
//                 if (lastReturned == null) {
//                     throw new IllegalStateException();
//                 }
//                 it.remove();
//                 lastReturned = null;
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.descendingSet(), userComparator);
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

    /**
     * Unmasks the sentinel back to {@code null}.
     */
//     @SuppressWarnings("unchecked")
//     private E unmask(Object o) {
//         if (o == NULL_SENTINEL)
//             return null;
//         // May throw ClassCastException – desired behaviour
//         return (E) o;
//     }
}