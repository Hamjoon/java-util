package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import java.util.SortedSet;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NavigableSet;
import java.util.AbstractSet;
import java.util.NoSuchElementException;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_last_Test {

    /**
     * Sentinel used to represent a real {@code null} when natural ordering is required.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying concurrent set that stores either real elements or the sentinel.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Thread‑safe {@link NavigableSet} implementation that permits {@code null}
     * elements by storing a unique sentinel internally.
     *
     * @param <E> element type
     */
    static class ConcurrentNavigableSetNullSafe<E> extends AbstractSet<E> implements NavigableSet<E> {

        /**
         * Sentinel used to represent a real {@code null} when natural ordering is required.
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * The underlying concurrent set that stores either real elements or the sentinel.
         */
        final NavigableSet<Object> internalSet;

        /**
         * Constructor for natural ordering.
         */
        public ConcurrentNavigableSetNullSafe() {
            this.internalSet = new ConcurrentSkipListSet<>(new Comparator<Object>() {

                @SuppressWarnings("unchecked")
                @Override
                public int compare(Object o1, Object o2) {
                    // Sentinel is always considered greater than any real element.
                    if (o1 == NULL_SENTINEL) {
                        return (o2 == NULL_SENTINEL) ? 0 : 1;
                    }
                    if (o2 == NULL_SENTINEL) {
                        return -1;
                    }
                    // Natural ordering – elements must be Comparable.
                    return ((Comparable<Object>) o1).compareTo(o2);
                }
            });
        }

        /**
         * Constructor with a custom comparator.
         */
        public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
            Comparator<Object> wrapped = (o1, o2) -> {
                if (o1 == NULL_SENTINEL && o2 == NULL_SENTINEL) {
                    return 0;
                }
                if (o1 == NULL_SENTINEL) {
                    // o1 represents null
                    return comparator.compare(null, (E) o2);
                }
                if (o2 == NULL_SENTINEL) {
                    // o2 represents null
                    return comparator.compare((E) o1, null);
                }
                return comparator.compare((E) o1, (E) o2);
            };
            this.internalSet = new ConcurrentSkipListSet<>(wrapped);
        }

        /**
         * Private constructor used for view subsets.
         */
        private ConcurrentNavigableSetNullSafe(NavigableSet<Object> internalSet) {
            this.internalSet = internalSet;
        }

        /**
         * Convert a possibly‑null element into the object stored in {@code internalSet}.
         */
        private Object maskNull(E e) {
            return e == null ? NULL_SENTINEL : e;
        }

        /**
         * Convert an object retrieved from {@code internalSet} back to the external element type.
         */
        @SuppressWarnings("unchecked")
        private E unmaskNull(Object o) {
            return (o == NULL_SENTINEL) ? null : (E) o;
        }

        /**
         * Helper to expose the elements as a regular {@link Set} for {@code equals}/{@code hashCode}.
         */
        private java.util.Set<E> toSet() {
            java.util.Set<E> s = new java.util.HashSet<>(size());
            for (E e : this) s.add(e);
            return s;
        }

        @Override
        public boolean add(E e) {
            return internalSet.add(maskNull(e));
        }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return internalSet.remove(maskNull(e));
        }

        @Override
        public void clear() {
            internalSet.clear();
        }

        @Override
        public boolean contains(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return internalSet.contains(maskNull(e));
        }

        @Override
        public int size() {
            return internalSet.size();
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<Object> it = internalSet.iterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return unmaskNull(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public E lower(E e) {
            return unmaskNull(internalSet.lower(maskNull(e)));
        }

        @Override
        public E floor(E e) {
            return unmaskNull(internalSet.floor(maskNull(e)));
        }

        @Override
        public E ceiling(E e) {
            return unmaskNull(internalSet.ceiling(maskNull(e)));
        }

        @Override
        public E higher(E e) {
            return unmaskNull(internalSet.higher(maskNull(e)));
        }

        @Override
        public E pollFirst() {
            return unmaskNull(internalSet.pollFirst());
        }

        @Override
        public E pollLast() {
            return unmaskNull(internalSet.pollLast());
        }

        @Override
        public E first() {
            return unmaskNull(internalSet.first());
        }

        @Override
        public E last() {
            // May throw NoSuchElementException if the set is empty – this matches the
            // contract of NavigableSet.last().
            Object o = internalSet.last();
            return unmaskNull(o);
        }

        @Override
        public Comparator<? super E> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super E> cmp = (Comparator<? super E>) internalSet.comparator();
            return cmp;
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

        @Override
        public NavigableSet<E> descendingSet() {
            return new ConcurrentNavigableSetNullSafe<>(internalSet.descendingSet());
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            NavigableSet<Object> sub = internalSet.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive);
            return new ConcurrentNavigableSetNullSafe<>(sub);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            NavigableSet<Object> head = internalSet.headSet(maskNull(toElement), inclusive);
            return new ConcurrentNavigableSetNullSafe<>(head);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            NavigableSet<Object> tail = internalSet.tailSet(maskNull(fromElement), inclusive);
            return new ConcurrentNavigableSetNullSafe<>(tail);
        }

        @Override
        public Iterator<E> descendingIterator() {
            final Iterator<Object> it = internalSet.descendingIterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return unmaskNull(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Set))
                return false;
            return this.toSet().equals(o);
        }

        @Override
        public int hashCode() {
            return this.toSet().hashCode();
        }
    }

    /**
     * Convert a possibly‑null element into the object stored in {@code internalSet}.
     */
//     private Object maskNull(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

    /**
     * Helper to expose the elements as a regular {@link Set} for equals/hashCode.
     */
//     private java.util.Set<E> toSet() {
//         java.util.Set<E> s = new java.util.HashSet<>(size());
//         for (E e : this) s.add(e);
//         return s;
//     }

    @Test
    void lastReturnsHighestElementWithNaturalOrdering() {
        // GIVEN a set with natural ordering containing several strings and a null
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // WHEN we request the last element
        String last = set.last();
        // THEN the sentinel representing null is considered the greatest element
        assertNull(last, "With natural ordering the last element should be null");
    }

    @Test
    void lastReturnsHighestElementWithCustomComparator() {
        // GIVEN a set ordered by string length (null is treated as length 0 → smallest)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0 → smallest
        assertTrue(set.add(null));
        // WHEN we request the last element
        String last = set.last();
        // THEN the element with the greatest length should be returned
        assertEquals("banana", last, "With length comparator the last element should be the longest string");
    }

    @Test
    void lastThrowsNoSuchElementExceptionWhenSetIsEmpty() {
        // GIVEN an empty set
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        // WHEN we call last()
        // THEN a NoSuchElementException must be thrown (contract of NavigableSet.last())
        assertThrows(NoSuchElementException.class, set::last);
    }

    @Test
    void lastReflectsChangesAfterRemoval() {
        // GIVEN a set with natural ordering containing several integers and a null
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(30));
        // null is the greatest element in natural order
        assertTrue(set.add(null));
        // Sanity check: last() currently returns null
        assertNull(set.last());
        // WHEN we remove the null sentinel
        assertTrue(set.remove(null));
        // THEN the new last element should be the greatest non‑null value (30)
        assertEquals(Integer.valueOf(30), set.last());
    }

    @Test
    void lastWorksWhenOnlyNullIsPresent() {
        // GIVEN a set that contains only the null element
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        // WHEN we request the last element
        String last = set.last();
        // THEN it should be null
        assertNull(last);
    }

    @Test
    void lastReturnsGreatestElementWhenAllElementsAreNonNull() {
        // GIVEN a set with natural ordering containing only regular (non‑null) strings
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("cherry"));
        // WHEN we request the last element
        String last = set.last();
        // THEN the greatest element according to natural ordering is returned
        assertEquals("cherry", last, "The last element should be the greatest string (\"cherry\")");
    }

    @Test
    void lastReturnsNullWhenNullIsGreatestElement() {
        // GIVEN a set that contains a normal element and a null element.
        // The null is masked internally and is considered greater than any non‑null.
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("z"));
        assertTrue(set.add(null));
        // WHEN we call last()
        String last = set.last();
        // THEN the wrapper should unmask the sentinel and return real null
        assertNull(last, "When the greatest element is the null‑mask, last() must return null");
    }

    @Test
    void lastPropagatesClassCastExceptionWhenInternalSetContainsWrongType() throws Exception {
        // GIVEN a mock internal set that returns an Integer as the last element
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = mock(NavigableSet.class);
        // Integer, but the wrapper expects String
        when(mockInternal.last()).thenReturn(123);
        // AND a ConcurrentNavigableSetNullSafe<String> whose internalSet is replaced by the mock
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, mockInternal);
        // WHEN we call last()
        // THEN a ClassCastException is thrown because unmaskNull attempts to cast Integer to String
        assertThrows(ClassCastException.class, set::last);
    }

    @Test
    void lastThrowsNullPointerExceptionWhenInternalSetIsNull() throws Exception {
        // GIVEN a subclass that leaves internalSet as null (we achieve this via reflection)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        // Force internalSet to null
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, null);
        // WHEN we call last()
        // THEN a NullPointerException is expected because the method dereferences internalSet
        assertThrows(NullPointerException.class, set::last);
    }

    /**
     * Convert an object retrieved from {@code internalSet} back to the external element type.
     */
//     @SuppressWarnings("unchecked")
//     private E unmaskNull(Object o) {
//         return (o == NULL_SENTINEL) ? null : (E) o;
//     }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(maskNull(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         // The cast is safe – if the object is not of type E we simply forward the
//         // masked value (which will not be present) and return false.
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return internalSet.remove(maskNull(e));
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//     }

//     @Override
//     public boolean contains(Object o) {
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return internalSet.contains(maskNull(e));
//     }

//     @Override
//     public int size() {
//         return internalSet.size();
//     }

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

//     @Override
//     public E lower(E e) {
//         return unmaskNull(internalSet.lower(maskNull(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return unmaskNull(internalSet.floor(maskNull(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         return unmaskNull(internalSet.ceiling(maskNull(e)));
//     }

//     @Override
//     public E higher(E e) {
//         return unmaskNull(internalSet.higher(maskNull(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return unmaskNull(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmaskNull(internalSet.pollLast());
//     }

//     @Override
//     public E first() {
//         return unmaskNull(internalSet.first());
//     }

//     @Override
//     public E last() {
//         // May throw NoSuchElementException if the set is empty – this matches the
//         // contract of NavigableSet.last().
//         // <-- potential ClassCastException is allowed to propagate
//         Object o = internalSet.last();
//         return unmaskNull(o);
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         // The underlying comparator works on Object; we safely cast it.
//         @SuppressWarnings("unchecked")
//         Comparator<? super E> cmp = (Comparator<? super E>) internalSet.comparator();
//         return cmp;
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
//     public NavigableSet<E> descendingSet() {
//         // Wrap the descending view of the internal set.
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.descendingSet());
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         NavigableSet<Object> sub = internalSet.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive);
//         return new ConcurrentNavigableSetNullSafe<>(sub);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         NavigableSet<Object> head = internalSet.headSet(maskNull(toElement), inclusive);
//         return new ConcurrentNavigableSetNullSafe<>(head);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         NavigableSet<Object> tail = internalSet.tailSet(maskNull(fromElement), inclusive);
//         return new ConcurrentNavigableSetNullSafe<>(tail);
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         final Iterator<Object> it = internalSet.descendingIterator();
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        return this.toSet().equals(o);
    }

    @Override
    public int hashCode() {
        return this.toSet().hashCode();
    }
}