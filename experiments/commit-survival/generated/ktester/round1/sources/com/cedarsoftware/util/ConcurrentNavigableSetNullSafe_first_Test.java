package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import java.util.SortedSet;
import java.util.Collection;
import java.util.NavigableSet;
import java.util.AbstractSet;
import java.util.NoSuchElementException;
import java.util.Comparator;
import java.util.Iterator;
import java.util.AbstractCollection;
import java.util.Set;
import java.util.HashSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_first_Test implements NavigableSet<E> {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Helper comparator that orders strings by length, treating {@code null} as the smallest element.
     */
    private static final Comparator<String> LENGTH_COMPARATOR = Comparator.comparingInt(s -> s == null ? 0 : s.length());

    /**
     * Sentinel object that represents a stored {@code null}.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The real concurrent set that stores either real elements or the sentinel.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Comparator supplied by the user (may be {@code null} for natural ordering).
     */
    private final Comparator<? super E> userComparator;

    @BeforeEach
    void setupBeforeEach() {
        // The concrete instance will be created inside each test method.
        set = null;
    }

    @AfterEach
    void teardownAfterEach() {
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Masks a {@code null} value with the sentinel.
     */
    private static Object mask(Object o) {
        return o == null ? NULL_SENTINEL : o;
    }

    /**
     * Helper to wrap a view of the internal set so that null‑masking is preserved.
     */
    private NavigableSet<E> wrapView(NavigableSet<Object> view) {
        return new AbstractSet<E>() {

            @Override
            public Iterator<E> iterator() {
                Iterator<Object> it = view.iterator();
                return new Iterator<E>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public E next() {
                        return unmask(it.next());
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public int size() {
                return view.size();
            }

            @Override
            public boolean contains(Object o) {
                return view.contains(mask(o));
            }

            @Override
            public boolean add(E e) {
                return view.add(mask(e));
            }

            @Override
            public boolean remove(Object o) {
                return view.remove(mask(o));
            }

            @Override
            public void clear() {
                view.clear();
            }
        };
    }

    @Test
    void firstReturnsLowestElement_NaturalOrdering() {
        set = new ConcurrentNavigableSetNullSafe<>();
        // natural ordering: null is considered less than any non‑null value
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // The first element should be {@code null}
        assertNull(set.first());
        // Remove null and verify the next first element
        assertTrue(set.remove(null));
        assertEquals("apple", set.first());
    }

    @Test
    void firstReturnsLowestElement_WithCustomComparator() {
        set = new ConcurrentNavigableSetNullSafe<>(LENGTH_COMPARATOR);
        // According to the comparator, ordering is by length, null (length 0) first
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0 (treated as smallest)
        assertTrue(set.add(null));
        // First should be null because comparator treats it as the smallest
        assertNull(set.first());
        // Remove null and verify the next first element (shortest string)
        assertTrue(set.remove(null));
        assertEquals("kiwi", set.first());
    }

    @Test
    void firstFromCollectionConstructor() {
        Collection<String> coll = Arrays.asList("delta", "alpha", null, "beta");
        set = new ConcurrentNavigableSetNullSafe<>(coll);
        // Natural ordering: null first, then alphabetical order
        assertNull(set.first());
        // After removing null, the first element should be the smallest string
        assertTrue(set.remove(null));
        assertEquals("alpha", set.first());
    }

    @Test
    void firstThrowsWhenSetIsEmpty() {
        set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.isEmpty());
        // NavigableSet.first() is specified to throw NoSuchElementException on empty sets
        assertThrows(NoSuchElementException.class, set::first);
    }

    @Test
    void firstReflectsConcurrentModifications() throws InterruptedException {
        // This test demonstrates that the first element is always the current smallest
        // even when other threads modify the set concurrently.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a range of numbers (as strings)
        for (int i = 100; i < 200; i++) {
            set.add(String.valueOf(i));
        }
        // Thread that continuously inserts smaller values
        Thread inserter = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                set.add(String.valueOf(i));
            }
        });
        inserter.start();
        inserter.join();
        // After all insertions, the smallest string (lexicographically) is "0"
        assertEquals("0", set.first());
    }

    /**
     * first() – returns smallest non‑null element (natural ordering).
     */
    @Test
    void firstReturnsSmallestNonNull_NaturalOrdering() {
        set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("cherry"));
        // No null present – the smallest element should be "apple"
        assertEquals("apple", set.first());
    }

    /**
     * first() – returns null when the set contains only a masked null.
     */
    @Test
    void firstReturnsNullWhenOnlyNullPresent() {
        set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        // The only element is the masked null, which must be unmasked to null
        assertNull(set.first());
    }

    /**
     * first() – respects a custom comparator (reverse order) without null.
     */
    @Test
    void firstRespectsReverseComparatorWithoutNull() {
        Comparator<String> reverse = Comparator.reverseOrder();
        set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        // In reverse order the “first” element is the greatest one: "cherry"
        assertEquals("cherry", set.first());
    }

    /**
     * first() – respects a custom comparator (reverse order) when null is present.
     */
    @Test
    void firstRespectsReverseComparatorWithNull() {
        Comparator<String> reverse = Comparator.reverseOrder();
        set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(set.add(null));
        assertTrue(set.add("apple"));
        // Masked null is always considered the smallest element, even with a reverse comparator
        assertNull(set.first());
    }

    /**
     * first() – returns next element after pollFirst().
     */
    @Test
    void firstAfterPollFirstReturnsNextElement() {
        set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        // pollFirst() should remove "apple"
        assertEquals("apple", set.pollFirst());
        // Now the first element must be "banana"
        assertEquals("banana", set.first());
    }

    /**
     * first() – works with non‑String generic type (Integer).
     */
    @Test
    void firstWorksWithIntegerGeneric() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(5));
        assertTrue(intSet.add(10));
        assertTrue(intSet.add(15));
        // Natural ordering of integers: 5 is the smallest
        assertEquals(Integer.valueOf(5), intSet.first());
    }

    /**
     * first() – throws ClassCastException on type mismatch inside internal set.
     */
    @Test
    void firstThrowsClassCastExceptionWhenInternalSetContainsWrongType() throws Exception {
        // Create a set that is declared to hold Strings
        ConcurrentNavigableSetNullSafe<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to obtain the private internalSet field
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> internalSet = (NavigableSet<Object>) internalField.get(stringSet);
        // Directly insert an Integer (bypassing the null‑masking logic)
        internalSet.add(123);
        // The wrapper's first() will retrieve the Integer and attempt to cast to String,
        // which must result in a ClassCastException.
        assertThrows(ClassCastException.class, stringSet::first);
    }

    /**
     * Unmasks the sentinel back to {@code null}.
     */
    @SuppressWarnings("unchecked")
    private E unmask(Object o) {
        return o == NULL_SENTINEL ? null : (E) o;
    }

    /**
     * Wraps the supplied comparator (or natural ordering) so that the sentinel
     * is always considered smaller than any other element.  This prevents
     * {@code NullPointerException}s when a reverse comparator (or any comparator
     * that does not accept {@code null}) is used.
     */
    @SuppressWarnings("unchecked")
    private Comparator<Object> wrapComparator(Comparator<? super E> comparator) {
        if (comparator == null) {
            return (a, b) -> {
                if (a == NULL_SENTINEL)
                    return (b == NULL_SENTINEL) ? 0 : -1;
                if (b == NULL_SENTINEL)
                    return 1;
                return ((Comparable<Object>) a).compareTo(b);
            };
        } else {
            return (a, b) -> {
                if (a == NULL_SENTINEL)
                    return (b == NULL_SENTINEL) ? 0 : -1;
                if (b == NULL_SENTINEL)
                    return 1;
                return comparator.compare((E) a, (E) b);
            };
        }
    }

    @Override
    public boolean add(E e) {
        return internalSet.add(mask(e));
    }

    @Override
    public E first() {
        Object o = internalSet.first();
        return unmask(o);
    }

    @Override
    public E pollFirst() {
        Object o = internalSet.pollFirst();
        return o == null ? null : unmask(o);
    }

    @Override
    public E lower(E e) {
        Object o = internalSet.lower(mask(e));
        return o == null ? null : unmask(o);
    }

    @Override
    public E floor(E e) {
        Object o = internalSet.floor(mask(e));
        return o == null ? null : unmask(o);
    }

    @Override
    public E ceiling(E e) {
        Object o = internalSet.ceiling(mask(e));
        return o == null ? null : unmask(o);
    }

    @Override
    public E higher(E e) {
        Object o = internalSet.higher(mask(e));
        return o == null ? null : unmask(o);
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {

            private final Iterator<Object> it = internalSet.iterator();

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public E next() {
                return unmask(it.next());
            }

            @Override
            public void remove() {
                it.remove();
            }
        };
    }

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
        return internalSet.contains(mask(o));
    }

    @Override
    public Object[] toArray() {
        Object[] raw = internalSet.toArray();
        int sz = raw.length;
        if (a.length < sz) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        }
        for (int i = 0; i < sz; i++) {
            a[i] = (T) (raw[i] == NULL_SENTINEL ? null : raw[i]);
        }
        if (a.length > sz) {
            a[sz] = null;
        }
        return a;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Object[] raw = internalSet.toArray();
        int sz = raw.length;
        if (a.length < sz) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        }
        for (int i = 0; i < sz; i++) {
            a[i] = (T) (raw[i] == NULL_SENTINEL ? null : raw[i]);
        }
        if (a.length > sz) {
            a[sz] = null;
        }
        return a;
    }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(mask(o));
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            changed |= add(e);
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Set<Object> masked = new HashSet<>(c.size());
        for (Object o : c) {
            masked.add(mask(o));
        }
        return internalSet.retainAll(masked);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> d = internalSet.descendingSet();
//         ???;
//     }

    @Override
    public Iterator<E> descendingIterator() {
        Iterator<Object> it = internalSet.descendingIterator();
        return new Iterator<E>() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public E next() {
                return unmask(it.next());
            }

            @Override
            public void remove() {
                it.remove();
            }
        };
    }

    @Override
    public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
        return subSet(fromElement, true, toElement, false);
    }

    @Override
    public NavigableSet<E> headSet(E toElement, boolean inclusive) {
        return headSet(toElement, false);
    }

    @Override
    public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
        return tailSet(fromElement, true);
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
    public Comparator<? super E> comparator() {
        return userComparator;
    }

    @Override
    public E last() {
        Object o = internalSet.last();
        return unmask(o);
    }

    @Override
    public E pollLast() {
        Object o = internalSet.pollLast();
        return o == null ? null : unmask(o);
    }
}