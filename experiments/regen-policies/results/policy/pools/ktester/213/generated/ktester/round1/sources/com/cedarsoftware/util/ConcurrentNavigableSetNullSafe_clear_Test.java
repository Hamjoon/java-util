package com.cedarsoftware.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NavigableSet;
import java.util.Iterator;
import java.util.Comparator;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_clear_Test {

    /**
     * The set instance used in each test.
     */
    private NavigableSet<String> set;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel object used to represent a {@code null} element inside the internal set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying ordered set – stores either real elements or the sentinel for {@code null}.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Modification counter – incremented on every structural change.
     */
//     private final AtomicLong modCount = new AtomicLong(0L);

//     private class NullSafeIterator implements Iterator<E> {

        private final Iterator<Object> it;

        private final long expectedModCount;

        private boolean exhausted = false;

        NullSafeIterator(Iterator<Object> it, long expectedModCount) {
            this.it = it;
            this.expectedModCount = expectedModCount;
        }

        private void checkMod() {
            if (exhausted)
                return;
            if (modCount.get() != expectedModCount) {
                // The set has been structurally modified – treat iterator as exhausted.
                exhausted = true;
            }
        }

        @Override
        public boolean hasNext() {
            checkMod();
            return !exhausted && it.hasNext();
        }

//         @Override
//         public E next() {
//             checkMod();
//             if (exhausted || !it.hasNext())
//                 throw new NoSuchElementException();
//             return unmaskNull(it.next());
//         }

        @Override
        public void remove() {
            checkMod();
            if (exhausted)
                throw new IllegalStateException("Iterator is exhausted");
            it.remove();
            // removal is a structural change – update the set's modCount
            modCount.incrementAndGet();
        }
    }

//     private class SubSetView extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<Object> backing;

        SubSetView(NavigableSet<Object> backing) {
            this.backing = backing;
        }

//         @Override
//         public Iterator<E> iterator() {
//             return new NullSafeIterator(backing.iterator(), modCount.get());
//         }

        @Override
        public int size() {
            return backing.size();
        }

//         @Override
//         public boolean add(E e) {
//             boolean changed = backing.add(maskNull(e));
//             if (changed)
//                 modCount.incrementAndGet();
//             return changed;
//         }

        @Override
        public boolean contains(Object o) {
            return backing.contains(maskNull(o));
        }

        @Override
        public boolean remove(Object o) {
            boolean changed = backing.remove(maskNull(o));
            if (changed)
                modCount.incrementAndGet();
            return changed;
        }

        @Override
        public void clear() {
            backing.clear();
            modCount.incrementAndGet();
        }

        /* The remaining NavigableSet methods delegate to the backing set,
           translating null ↔ sentinel where necessary. */
//         @Override
//         public E lower(E e) {
//             return unmaskNull(backing.lower(maskNull(e)));
//         }

//         @Override
//         public E floor(E e) {
//             return unmaskNull(backing.floor(maskNull(e)));
//         }

//         @Override
//         public E ceiling(E e) {
//             return unmaskNull(backing.ceiling(maskNull(e)));
//         }

//         @Override
//         public E higher(E e) {
//             return unmaskNull(backing.higher(maskNull(e)));
//         }

//         @Override
//         public E pollFirst() {
//             return unmaskNull(backing.pollFirst());
//         }

//         @Override
//         public E pollLast() {
//             return unmaskNull(backing.pollLast());
//         }

//         @Override
//         public Comparator<? super E> comparator() {
//             Comparator<? super Object> c = backing.comparator();
//             return (c == null) ? null : (o1, o2) -> c.compare(maskNull(o1), maskNull(o2));
//         }

//         @Override
//         public E first() {
//             return unmaskNull(backing.first());
//         }

//         @Override
//         public E last() {
//             return unmaskNull(backing.last());
//         }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             return new SubSetView(backing.descendingSet());
//         }

//         @Override
//         public Iterator<E> descendingIterator() {
//             return new NullSafeIterator(backing.descendingIterator(), modCount.get());
//         }

//         @Override
//         public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//             return ConcurrentNavigableSetNullSafe.this.subSet(fromElement, fromInclusive, toElement, toInclusive);
//         }

//         @Override
//         public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//             return ConcurrentNavigableSetNullSafe.this.headSet(toElement, inclusive);
//         }

//         @Override
//         public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//             return ConcurrentNavigableSetNullSafe.this.tailSet(fromElement, inclusive);
//         }
    }

    /* --------------------------------------------------------------------- */
//     private static class NullAwareComparator<T> implements Comparator<Object>, Serializable {

        private static final long serialVersionUID = 1L;

        // may be null for natural order
        private final Comparator<? super T> delegate;

        NullAwareComparator(Comparator<? super T> delegate) {
            this.delegate = delegate;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            boolean n1 = o1 == NULL_SENTINEL;
            boolean n2 = o2 == NULL_SENTINEL;
            if (n1 && n2)
                return 0;
            // null is greatest
            if (n1)
                return 1;
            if (n2)
                return -1;
            if (delegate != null)
                return delegate.compare((T) o1, (T) o2);
            // natural ordering
            return ((Comparable<Object>) o1).compareTo(o2);
        }
    }

    /**
     * Creates a fresh {@link ConcurrentNavigableSetNullSafe} before each test.
     * The default constructor (natural ordering) is sufficient for the
     * {@code clear()} behaviour verification.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    /* --------------------------------------------------------------------- */
    private Object maskNull(Object o) {
        return o == null ? NULL_SENTINEL : o;
    }

    /**
     * Verifies that {@code clear()} removes all elements, including a masked
     * {@code null}, and leaves the set empty.
     */
    @Test
    void testClearRemovesAllElements() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        assertEquals(4, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("cherry"));
        assertTrue(set.contains(null));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be zero after clear()");
        assertFalse(set.contains("apple"));
        assertFalse(set.contains("banana"));
        assertFalse(set.contains("cherry"));
        assertFalse(set.contains(null));
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator should have no elements after clear()");
    }

    /**
     * Ensures that invoking {@code clear()} on an already empty set does not
     * throw and leaves the set unchanged (still empty).
     */
    @Test
    void testClearOnEmptySet() {
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        set.clear();
        assertTrue(set.isEmpty(), "Empty set should remain empty after clear()");
        assertEquals(0, set.size(), "Size should still be zero after clear()");
    }

    /**
     * After a clear, the set must be reusable – new elements can be added and
     * behave as expected.
     */
    @Test
    void testClearThenReuseSet() {
        set.add("first");
        set.add(null);
        assertEquals(2, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        assertTrue(set.add("second"));
        assertTrue(set.add("third"));
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        Iterator<String> it = set.iterator();
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Verifies that {@code clear()} works correctly when the set is created with
     * a custom comparator.
     */
    @Test
    void testClearWithComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        set.add("a");
        set.add("abcd");
        set.add(null);
        set.add("ab");
        assertEquals(4, set.size());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /**
     * Basic functionality: clear a non‑empty {@code Integer} set.
     * The set should be empty afterwards (size 0, {@code isEmpty()} true)
     * and its iterator must have no elements.
     */
    @Test
    void testClearIntegerSetBasic() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(10));
        assertTrue(intSet.add(20));
        assertTrue(intSet.add(30));
        assertEquals(3, intSet.size());
        assertFalse(intSet.isEmpty());
        intSet.clear();
        assertEquals(0, intSet.size(), "Size should be zero after clear()");
        assertTrue(intSet.isEmpty(), "Set should be empty after clear()");
        assertFalse(intSet.iterator().hasNext(), "Iterator should be exhausted after clear()");
    }

    /**
     * Clear an already empty {@code String} set – no exception should be thrown
     * and the set remains empty.
     */
    @Test
    void testClearAlreadyEmptyStringSet() {
        assertTrue(set.isEmpty());
        assertDoesNotThrow(() -> set.clear(), "clear() on an empty set should not throw");
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /**
     * Clear a set that previously contained only a {@code null} element.
     * After clearing, the set must be empty.
     */
    @Test
    void testClearSetContainingOnlyNull() {
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        assertTrue(set.contains(null));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clearing the sole null element");
        assertEquals(0, set.size());
        assertFalse(set.contains(null));
    }

    /**
     * Ensure that calling {@code clear()} while an iterator is still active
     * does not throw {@code IllegalStateException} or {@code ConcurrentModificationException}.
     * The iterator should simply become exhausted.
     */
    @Test
    void testClearWhileIteratorActive() {
        set.add("x");
        set.add("y");
        set.add("z");
        Iterator<String> iterator = set.iterator();
        assertTrue(iterator.hasNext());
        assertDoesNotThrow(() -> set.clear(), "clear() should not throw when iterator is active");
        assertFalse(iterator.hasNext(), "Iterator should report no further elements after clear()");
        assertThrows(java.util.NoSuchElementException.class, iterator::next, "Calling next() on exhausted iterator should throw NoSuchElementException");
    }

    /**
     * Verify that {@code clear()} clears elements added via a {@code subSet} view.
     * After clearing the main set, both the main set and the sub‑set view must be empty.
     */
    @Test
    void testClearAfterAddingThroughSubSetView() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> sub = intSet.subSet(10, true, 20, false);
        assertTrue(sub.add(12));
        assertTrue(sub.add(15));
        assertEquals(2, sub.size(), "Sub‑set view size should be 2 after additions");
        assertEquals(2, intSet.size(), "Backing set size should be 2 after sub‑set additions");
        assertTrue(intSet.contains(12));
        assertTrue(intSet.contains(15));
        intSet.clear();
        assertTrue(intSet.isEmpty(), "Backing set should be empty after clear()");
        assertTrue(sub.isEmpty(), "Sub‑set view should be empty after clear()");
        assertEquals(0, intSet.size());
        assertEquals(0, sub.size());
    }

//     @SuppressWarnings("unchecked")
//     private E unmaskNull(Object o) {
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public boolean add(E e) {
//         // defensive
//         Objects.requireNonNull(internalSet);
//         boolean changed = internalSet.add(maskNull(e));
//         if (changed)
//             modCount.incrementAndGet();
//         return changed;
//     }

//     @Override
//     public boolean remove(Object o) {
//         boolean changed = internalSet.remove(maskNull(o));
//         if (changed)
//             modCount.incrementAndGet();
//         return changed;
//     }

//     @Override
//     public boolean contains(Object o) {
//         return internalSet.contains(maskNull(o));
//     }

//     @Override
//     public int size() {
//         return internalSet.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalSet.isEmpty();
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//         // invalidate existing iterators
//         modCount.incrementAndGet();
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Iterator<E> iterator() {
//         return new NullSafeIterator(internalSet.iterator(), modCount.get());
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         Object lo = maskNull(fromElement);
//         Object hi = maskNull(toElement);
//         NavigableSet<Object> sub = internalSet.subSet(lo, fromInclusive, hi, toInclusive);
//         return new SubSetView(sub);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         Object hi = maskNull(toElement);
//         NavigableSet<Object> sub = internalSet.headSet(hi, inclusive);
//         return new SubSetView(sub);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         Object lo = maskNull(fromElement);
//         NavigableSet<Object> sub = internalSet.tailSet(lo, inclusive);
//         return new SubSetView(sub);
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

    /* --------------------------------------------------------------------- */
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
//     public Comparator<? super E> comparator() {
//         Comparator<? super Object> c = internalSet.comparator();
//         return (c == null) ? null : (o1, o2) -> c.compare(maskNull(o1), maskNull(o2));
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
//         return new SubSetView(internalSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new NullSafeIterator(internalSet.descendingIterator(), modCount.get());
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         for (Object o : c) changed |= remove(o);
//         return changed;
//     }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size()];
        int i = 0;
        for (E e : this) arr[i++] = e;
        return arr;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int i = 0;
        for (E e : this) arr[i++] = (T) e;
        if (arr.length > sz)
            arr[sz] = null;
        return arr;
    }
}