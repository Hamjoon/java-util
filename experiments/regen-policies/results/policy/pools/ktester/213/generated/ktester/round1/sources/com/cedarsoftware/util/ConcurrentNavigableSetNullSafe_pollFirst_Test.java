package com.cedarsoftware.util;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_pollFirst_Test extends AbstractSet<E> implements NavigableSet<E> {

    private NavigableSet<String> set;

    /**
     * Sentinel object used to represent a stored {@code null}.
     */
    private static final Object NULL = new Object();

    /**
     * The real concurrent set that stores either real elements or the {@code NULL} sentinel.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? super E> userComparator;

    /**
     * Comparator used by {@code internalSet}. It knows how to compare the sentinel.
     */
    @SuppressWarnings("unchecked")
    private final Comparator<Object> internalComparator = (o1, o2) -> {
        if (o1 == NULL) {
            // null is greatest
            return (o2 == NULL) ? 0 : 1;
        }
        if (o2 == NULL) {
            return -1;
        }
//         E e1 = (E) o1;
//         E e2 = (E) o2;
        if (userComparator != null) {
            return userComparator.compare(e1, e2);
        }
        // natural ordering – rely on Comparable
//         return ((Comparable<E>) e1).compareTo(e2);
    };

    /* ---------------------------------------------------------------------- */
//     private class ViewSet extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<Object> delegate;

        ViewSet(NavigableSet<Object> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Iterator<E> iterator() {
//             final Iterator<Object> it = delegate.iterator();
//             return new Iterator<E>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public E next() {
//                     return unmaskNull(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

        @Override
        public int size() {
            return delegate.size();
        }

//         @Override
//         public boolean add(E e) {
//             return delegate.add(maskNull(e));
//         }

//         @Override
//         public boolean contains(Object o) {
//             return delegate.contains(maskNull((E) o));
//         }

        @Override
        public void clear() {
            delegate.clear();
        }

//         @Override
//         public E lower(E e) {
//             return unmaskNull(delegate.lower(maskNull(e)));
//         }

//         @Override
//         public E floor(E e) {
//             return unmaskNull(delegate.floor(maskNull(e)));
//         }

//         @Override
//         public E ceiling(E e) {
//             return unmaskNull(delegate.ceiling(maskNull(e)));
//         }

//         @Override
//         public E higher(E e) {
//             return unmaskNull(delegate.higher(maskNull(e)));
//         }

//         @Override
//         public E pollFirst() {
//             return unmaskNull(delegate.pollFirst());
//         }

//         @Override
//         public E pollLast() {
//             return unmaskNull(delegate.pollLast());
//         }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             return new DescendingSetView();
//         }

//         @Override
//         public Iterator<E> descendingIterator() {
//             final Iterator<Object> it = delegate.descendingIterator();
//             return new Iterator<E>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public E next() {
//                     return unmaskNull(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

//         @Override
//         public NavigableSet<E> subSet(E from, boolean fromInclusive, E to, boolean toInclusive) {
//             return new ViewSet(delegate.subSet(maskNull(from), fromInclusive, maskNull(to), toInclusive));
//         }

//         @Override
//         public NavigableSet<E> headSet(E to, boolean inclusive) {
//             return new ViewSet(delegate.headSet(maskNull(to), inclusive));
//         }

//         @Override
//         public NavigableSet<E> tailSet(E from, boolean inclusive) {
//             return new ViewSet(delegate.tailSet(maskNull(from), inclusive));
//         }

//         @Override
//         public Comparator<? super E> comparator() {
//             return userComparator;
//         }

//         @Override
//         public E first() {
//             return unmaskNull(delegate.first());
//         }

//         @Override
//         public E last() {
//             return unmaskNull(delegate.last());
//         }
    }

    /**
     * View for {@link #descendingSet()}.
     */
    private class DescendingSetView extends ViewSet {

        DescendingSetView() {
            super(internalSet.descendingSet());
        }
    }

    @ExtendWith(MockitoExtension.class)
    class ConcurrentNavigableSetNullSafePollFirstTest {

        private NavigableSet<String> set;

        @BeforeEach
        void setupBeforeEach() {
            // Default constructor – natural ordering (null is treated as the greatest element)
            set = new ConcurrentNavigableSetNullSafe<>();
        }

        @AfterEach
        void teardownAfterEach() {
            if (set != null) {
                set.clear();
            }
        }

        /**
         * Helper that uses reflection to replace the private {@code internalSet}
         * field of a {@link ConcurrentNavigableSetNullSafe} instance with a supplied mock.
         */
        private static void injectMockInternalSet(ConcurrentNavigableSetNullSafe<?> target, NavigableSet<Object> mockInternal) throws Exception {
            Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            field.setAccessible(true);
            field.set(target, mockInternal);
        }

        @Test
        void pollFirst_NaturalOrder_ReturnsAndRemovesFirstElement() {
            // given
            assertTrue(set.add("apple"));
            assertTrue(set.add("banana"));
            assertTrue(set.add(null));
            assertTrue(set.add("cherry"));
            // when
            String first = set.pollFirst();
            // then
            assertEquals("apple", first, "pollFirst should return the smallest element (natural order)");
            assertEquals(3, set.size());
            assertFalse(set.contains("apple"));
            // subsequent calls should continue to return elements in order
            assertEquals("banana", set.pollFirst());
            assertEquals("cherry", set.pollFirst());
            // null is the greatest element, now removed
            assertNull(set.pollFirst());
            // set is empty – should return null
            assertNull(set.pollFirst());
            assertTrue(set.isEmpty());
        }

        @Test
        void pollFirst_WithLengthComparator_HandlesNullFirst() {
            // given – a comparator that orders strings by length, treating null as length 0
            Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
            set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
            // length 4
            assertTrue(set.add("kiwi"));
            // length 5
            assertTrue(set.add("apple"));
            // length 6
            assertTrue(set.add("banana"));
            // length 0 (should be first)
            assertTrue(set.add(null));
            // when
            String first = set.pollFirst();
            // then
            assertNull(first, "With the length comparator, null (length 0) is the first element");
            assertEquals(3, set.size());
            assertFalse(set.contains(null));
            // remaining order should be kiwi, apple, banana
            Iterator<String> it = set.iterator();
            assertEquals("kiwi", it.next());
            assertEquals("apple", it.next());
            assertEquals("banana", it.next());
            assertFalse(it.hasNext());
        }

        @Test
        void pollFirst_EmptySet_ReturnsNull() {
            // given – an empty set (already created in @BeforeEach)
            // when
            String result = set.pollFirst();
            // then
            assertNull(result, "pollFirst on an empty set should return null");
            assertTrue(set.isEmpty());
        }

        @Test
        void pollFirst_SingleNonNullElement_ReturnsThatElement() {
            // given
            assertTrue(set.add("alpha"));
            // when
            String first = set.pollFirst();
            // then
            assertEquals("alpha", first, "pollFirst should return the only element present");
            assertTrue(set.isEmpty(), "Set must be empty after the element is removed");
        }

        @Test
        void pollFirst_NullElement_ReturnsNull() {
            // given – the class masks null internally
            assertTrue(set.add(null));
            // when
            String first = set.pollFirst();
            // then
            assertNull(first, "pollFirst must return null when the stored element is the masked null");
            assertTrue(set.isEmpty(), "Set must be empty after removing the null element");
        }

        @Test
        void pollFirst_TwoElements_NonNullFirstThenNull() {
            // given – a non‑null element and a masked null
            assertTrue(set.add("first"));
            assertTrue(set.add(null));
            // when – first call should return the natural smallest element ("first")
            String first = set.pollFirst();
            // then
            assertEquals("first", first, "The smallest non‑null element should be returned first");
            assertEquals(1, set.size());
            assertFalse(set.contains("first"));
            // when – second call should now return the masked null
            String second = set.pollFirst();
            // then
            assertNull(second, "After removing the non‑null element, the next pollFirst must return null");
            assertTrue(set.isEmpty(), "Set should be empty after both elements are removed");
        }

        @Test
        void pollFirst_InternalSetThrowsUnsupportedOperationException() throws Exception {
            // given – a mock internalSet that throws on pollFirst()
            @SuppressWarnings("unchecked")
            NavigableSet<Object> mockInternal = mock(NavigableSet.class);
            when(mockInternal.pollFirst()).thenThrow(new UnsupportedOperationException("not supported"));
            // create a fresh instance and replace its private internalSet field
            ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
            injectMockInternalSet(spySet, mockInternal);
            // when / then – the exception must propagate unchanged
            UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, spySet::pollFirst, "pollFirst should propagate UnsupportedOperationException from internalSet");
            assertEquals("not supported", ex.getMessage());
        }

        @Test
        void pollFirst_InternalSetReturnsWrongType_ThrowsClassCastException() throws Exception {
            // given – internalSet returns an Integer while the generic type is String
            @SuppressWarnings("unchecked")
            NavigableSet<Object> mockInternal = mock(NavigableSet.class);
            // Integer
            when(mockInternal.pollFirst()).thenReturn(42);
            ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
            injectMockInternalSet(spySet, mockInternal);
            // when / then – a ClassCastException must be thrown when unmaskNull casts
            assertThrows(ClassCastException.class, spySet::pollFirst, "pollFirst should throw ClassCastException when internalSet returns an element of the wrong type");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – natural ordering (null is treated as the greatest element)
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set in case a test leaves elements behind
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Helper that uses reflection to replace the private {@code internalSet}
     * field of a {@link ConcurrentNavigableSetNullSafe} instance with a supplied mock.
     */
    private static void injectMockInternalSet(ConcurrentNavigableSetNullSafe<?> target, NavigableSet<Object> mockInternal) throws Exception {
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(target, mockInternal);
    }

    /**
     * Masks a possibly {@code null} element.
     */
//     private Object maskNull(E e) {
//         return e == null ? NULL : e;
//     }

    @Test
    void pollFirst_NaturalOrder_ReturnsAndRemovesFirstElement() {
        // given
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // when
        String first = set.pollFirst();
        // then
        assertEquals("apple", first, "pollFirst should return the smallest element (natural order)");
        assertEquals(3, set.size());
        assertFalse(set.contains("apple"));
        // subsequent calls should continue to return elements in order
        assertEquals("banana", set.pollFirst());
        assertEquals("cherry", set.pollFirst());
        // null is the greatest element, now removed
        assertNull(set.pollFirst());
        // set is empty – should return null
        assertNull(set.pollFirst());
        assertTrue(set.isEmpty());
    }

    @Test
    void pollFirst_WithLengthComparator_HandlesNullFirst() {
        // given – a comparator that orders strings by length, treating null as length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0 (should be first)
        assertTrue(set.add(null));
        // when
        String first = set.pollFirst();
        // then
        assertNull(first, "With the length comparator, null (length 0) is the first element");
        assertEquals(3, set.size());
        assertFalse(set.contains(null));
        // remaining order should be kiwi, apple, banana
        Iterator<String> it = set.iterator();
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void pollFirst_EmptySet_ReturnsNull() {
        // given – an empty set (already created in @BeforeEach)
        // when
        String result = set.pollFirst();
        // then
        assertNull(result, "pollFirst on an empty set should return null");
        assertTrue(set.isEmpty());
    }

    @Test
    void pollFirst_SingleNonNullElement_ReturnsThatElement() {
        // given
        assertTrue(set.add("alpha"));
        // when
        String first = set.pollFirst();
        // then
        assertEquals("alpha", first, "pollFirst should return the only element present");
        assertTrue(set.isEmpty(), "Set must be empty after the element is removed");
    }

    @Test
    void pollFirst_NullElement_ReturnsNull() {
        // given – the class masks null internally
        assertTrue(set.add(null));
        // when
        String first = set.pollFirst();
        // then
        assertNull(first, "pollFirst must return null when the stored element is the masked null");
        assertTrue(set.isEmpty(), "Set must be empty after removing the null element");
    }

    @Test
    void pollFirst_TwoElements_NonNullFirstThenNull() {
        // given – a non‑null element and a masked null
        assertTrue(set.add("first"));
        assertTrue(set.add(null));
        // when – first call should return the natural smallest element ("first")
        String first = set.pollFirst();
        // then
        assertEquals("first", first, "The smallest non‑null element should be returned first");
        assertEquals(1, set.size());
        assertFalse(set.contains("first"));
        // when – second call should now return the masked null
        String second = set.pollFirst();
        // then
        assertNull(second, "After removing the non‑null element, the next pollFirst must return null");
        assertTrue(set.isEmpty(), "Set should be empty after both elements are removed");
    }

    @Test
    void pollFirst_InternalSetThrowsUnsupportedOperationException() throws Exception {
        // given – a mock internalSet that throws on pollFirst()
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = mock(NavigableSet.class);
        when(mockInternal.pollFirst()).thenThrow(new UnsupportedOperationException("not supported"));
        // create a fresh instance and replace its private internalSet field
        ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
        injectMockInternalSet(spySet, mockInternal);
        // when / then – the exception must propagate unchanged
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, spySet::pollFirst, "pollFirst should propagate UnsupportedOperationException from internalSet");
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void pollFirst_InternalSetReturnsWrongType_ThrowsClassCastException() throws Exception {
        // given – internalSet returns an Integer while the generic type is String
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = mock(NavigableSet.class);
        // Integer
        when(mockInternal.pollFirst()).thenReturn(42);
        ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
        injectMockInternalSet(spySet, mockInternal);
        // when / then – a ClassCastException must be thrown when unmaskNull casts
        assertThrows(ClassCastException.class, spySet::pollFirst, "pollFirst should throw ClassCastException when internalSet returns an element of the wrong type");
    }

    /**
     * Unmasks the internal sentinel back to {@code null}.
     */
//     @SuppressWarnings("unchecked")
//     private E unmaskNull(Object o) {
//         if (o == NULL) {
//             return null;
//         }
//         return (E) o;
//     }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(maskNull(e));
//     }

    @Override
    public void clear() {
        internalSet.clear();
    }

//     @Override
//     public boolean contains(Object o) {
//         return internalSet.contains(maskNull((E) o));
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

    @Override
    public int size() {
        return internalSet.size();
    }

//     @Override
//     public E pollFirst() {
//         return unmaskNull(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmaskNull(internalSet.pollLast());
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
//     public E first() {
//         return unmaskNull(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmaskNull(internalSet.last());
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new DescendingSetView();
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
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }
}