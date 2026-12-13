package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Consumer;

// class ConcurrentNavigableSetNullSafe_headSet_Test implements NavigableSet<E> {

    private NavigableSet<String> set;

    /**
     * The unique sentinel that represents a {@code null} element internally.
     */
    private static final Object SENTINEL = new Object();

    /**
     * Original comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * The real concurrent set that stores objects (including the sentinel).
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Simple wrapper that maps between {@code Object} and {@code E}.
     */
//     private final class View extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<Object> delegate;

        View(NavigableSet<Object> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Iterator<E> iterator() {
//             return new Iterator<E>() {
// 
//                 private final Iterator<Object> it = delegate.iterator();
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public E next() {
//                     return unmap(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
// 
//                 @Override
//                 public void forEachRemaining(Consumer<? super E> action) {
//                     Objects.requireNonNull(action);
//                     it.forEachRemaining(o -> action.accept(unmap(o)));
//                 }
//             };
//         }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o == null ? SENTINEL : o);
        }

//         @Override
//         public boolean add(E e) {
//             return delegate.add(map(e));
//         }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o == null ? SENTINEL : o);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

//         @Override
//         public E lower(E e) {
//             Object r = delegate.lower(map(e));
//             return r == null ? null : unmap(r);
//         }

//         @Override
//         public E floor(E e) {
//             Object r = delegate.floor(map(e));
//             return r == null ? null : unmap(r);
//         }

//         @Override
//         public E ceiling(E e) {
//             Object r = delegate.ceiling(map(e));
//             return r == null ? null : unmap(r);
//         }

//         @Override
//         public E higher(E e) {
//             Object r = delegate.higher(map(e));
//             return r == null ? null : unmap(r);
//         }

//         @Override
//         public E pollFirst() {
//             Object r = delegate.pollFirst();
//             return r == null ? null : unmap(r);
//         }

//         @Override
//         public E pollLast() {
//             Object r = delegate.pollLast();
//             return r == null ? null : unmap(r);
//         }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             return wrapView(delegate.descendingSet());
//         }

//         @Override
//         public Iterator<E> descendingIterator() {
//             return wrapView(delegate.descendingSet()).iterator();
//         }

//         @Override
//         public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//             return wrapView(delegate.subSet(map(fromElement), fromInclusive, map(toElement), toInclusive));
//         }

//         @Override
//         public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//             return wrapView(delegate.headSet(map(toElement), inclusive));
//         }

//         @Override
//         public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//             return wrapView(delegate.tailSet(map(fromElement), inclusive));
//         }

//         @Override
//         public Comparator<? super E> comparator() {
//             return originalComparator;
//         }

//         @Override
//         public E first() {
//             Object r = delegate.first();
//             return unmap(r);
//         }

//         @Override
//         public E last() {
//             Object r = delegate.last();
//             return unmap(r);
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set to help GC and avoid cross‑test contamination
        if (set != null) {
            set.clear();
        }
    }

//     private static Stream<Arguments> normalBehaviorProvider() {
//         return Stream.of(Arguments.of(3, true, List.of(1, 2, 3)), Arguments.of(3, false, List.of(1, 2)), Arguments.of(6, true, List.of(1, 2, 3, 4, 5)), Arguments.of(0, false, List.of()));
//     }

//     private static Stream<Arguments> nullElementAbsentProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

//     private static Stream<Arguments> boundaryProvider() {
//         return Stream.of(Arguments.of(5, true, List.of(1, 2, 3, 4, 5)), Arguments.of(5, false, List.of(1, 2, 3, 4)), Arguments.of(1, false, List.of()), Arguments.of(1, true, List.of(1)));
//     }

//     private static Stream<Arguments> nullPresentProvider() {
//         return Stream.of(Arguments.of(null, true, List.of((Integer) null)), Arguments.of(null, false, List.of()), Arguments.of(2, true, List.of((Integer) null, 1, 2)));
//     }

//     private static Stream<Arguments> descendingComparatorProvider() {
//         return Stream.of(Arguments.of(3, true, List.of(5, 4, 3)), Arguments.of(3, false, List.of(5, 4)), Arguments.of(6, false, List.of()));
//     }

    /**
     * Translate a possibly {@code null} element to the internal representation.
     */
//     private Object map(E e) {
//         return e == null ? SENTINEL : e;
//     }

    /**
     * Wrap the user comparator so that the sentinel can be compared safely.
     */
    private static Comparator<Object> wrapComparator(Comparator<?> user) {
        return (a, b) -> {
            // both are sentinel → equal
            if (a == SENTINEL && b == SENTINEL)
                return 0;
            // sentinel is defined as the smallest element
            if (a == SENTINEL)
                return -1;
            if (b == SENTINEL)
                return 1;
            // Neither is sentinel – delegate to the user comparator (or natural order)
            if (user != null) {
                @SuppressWarnings("unchecked")
                Comparator<Object> c = (Comparator<Object>) user;
                return c.compare(a, b);
            }
            @SuppressWarnings("unchecked")
            Comparable<Object> ca = (Comparable<Object>) a;
            return ca.compareTo(b);
        };
    }

    /**
     * Obtain a view of the internal set that respects the sentinel mapping.
     */
//     private NavigableSet<E> wrapView(NavigableSet<Object> view) {
//         return new View(view);
//     }

//     @Test
//     void headSetExclusive() {
//         NavigableSet<String> head = set.headSet("banana", false);
//         assertNotNull(head);
//         assertEquals(1, head.size());
//         // Only "apple" should be present (null is ordered after non‑null elements)
//         assertTrue(head.contains("apple"));
//         assertFalse(head.contains("banana"));
//         assertFalse(head.contains(null));
//         // The view is backed by the original set – adding through the view reflects in the original
//         assertTrue(head.add("avocado"));
//         assertTrue(set.contains("avocado"));
//     }

//     @Test
//     void headSetInclusive() {
//         NavigableSet<String> head = set.headSet("banana", true);
//         assertNotNull(head);
//         assertEquals(2, head.size());
//         assertTrue(head.contains("apple"));
//         assertTrue(head.contains("banana"));
//         assertFalse(head.contains(null));
//     }

//     @Test
//     void headSetToNullInclusive() {
//         NavigableSet<String> head = set.headSet(null, true);
//         assertNotNull(head);
//         // All elements, including the null sentinel, should be present
//         assertEquals(4, head.size());
//         assertTrue(head.contains("apple"));
//         assertTrue(head.contains("banana"));
//         assertTrue(head.contains("cherry"));
//         assertTrue(head.contains(null));
//     }

//     @Test
//     void headSetToNullExclusive() {
//         NavigableSet<String> head = set.headSet(null, false);
//         assertNotNull(head);
//         // All non‑null elements should be present
//         assertEquals(3, head.size());
//         assertTrue(head.contains("apple"));
//         assertTrue(head.contains("banana"));
//         assertTrue(head.contains("cherry"));
//         assertFalse(head.contains(null));
//     }

//     @Test
//     void headSetWithComparatorInclusive() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         compSet.add("kiwi");
//         // length 5
//         compSet.add("apple");
//         // length 6
//         compSet.add("banana");
//         // length 0 (sentinel)
//         compSet.add(null);
//         // Order: null, kiwi, apple, banana
//         NavigableSet<String> head = compSet.headSet("banana", false);
//         assertNotNull(head);
//         assertEquals(3, head.size());
//         assertTrue(head.contains(null));
//         assertTrue(head.contains("kiwi"));
//         assertTrue(head.contains("apple"));
//         assertFalse(head.contains("banana"));
//     }

//     @Test
//     void headSetModificationReflectsInOriginal() {
//         NavigableSet<String> head = set.headSet("cherry", true);
//         assertTrue(head.remove("banana"));
//         assertFalse(set.contains("banana"));
//         // apple, cherry (null is after cherry, not included)
//         assertEquals(2, head.size());
//     }

    /* ---------- Normal behavior with non‑null element ---------- */
//     @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
//     @MethodSource("normalBehaviorProvider")
//     void headSetNormalBehavior(Integer toElement, boolean inclusive, List<Integer> expected) {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         // Populate {1,2,3,4,5}
//         for (int i = 1; i <= 5; i++) intSet.add(i);
//         NavigableSet<Integer> head = intSet.headSet(toElement, inclusive);
//         assertIterableEquals(expected, head);
//     }

    /* ---------- Null element handling (set does NOT contain null) ---------- */
//     @ParameterizedTest(name = "[{index}] toElement=null, inclusive={1} → empty")
//     @MethodSource("nullElementAbsentProvider")
//     void headSetNullAbsent(boolean inclusive) {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         // Populate {1,2,3}
//         intSet.addAll(List.of(1, 2, 3));
//         NavigableSet<Integer> head = intSet.headSet(null, inclusive);
//         assertTrue(head.isEmpty(), "Result should be empty when the set has no null element");
//     }

    /* ---------- Empty internal set ---------- */
//     @Test
//     void headSetOnEmptySet() {
//         NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
//         NavigableSet<Integer> head = empty.headSet(10, true);
//         assertTrue(head.isEmpty(), "headSet on an empty set must be empty");
//     }

    /* ---------- Boundary conditions with extreme elements ---------- */
//     @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
//     @MethodSource("boundaryProvider")
//     void headSetBoundaryConditions(Integer toElement, boolean inclusive, List<Integer> expected) {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         // Populate {1,2,3,4,5}
//         for (int i = 1; i <= 5; i++) intSet.add(i);
//         NavigableSet<Integer> head = intSet.headSet(toElement, inclusive);
//         assertIterableEquals(expected, head);
//     }

    /* ---------- Null element present in the set ---------- */
//     @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
//     @MethodSource("nullPresentProvider")
//     void headSetNullPresent(Object toElement, boolean inclusive, List<Integer> expected) {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         // sentinel for null
//         intSet.add(null);
//         intSet.addAll(List.of(1, 2));
//         @SuppressWarnings("unchecked")
//         NavigableSet<Integer> head = intSet.headSet((Integer) toElement, inclusive);
//         assertIterableEquals(expected, head);
//     }

    /* ---------- Custom comparator ordering (descending) ---------- */
//     @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
//     @MethodSource("descendingComparatorProvider")
//     void headSetDescendingComparator(Integer toElement, boolean inclusive, List<Integer> expected) {
//         Comparator<Integer> descending = Comparator.reverseOrder();
//         NavigableSet<Integer> compSet = new ConcurrentNavigableSetNullSafe<>(descending);
//         compSet.addAll(List.of(1, 2, 3, 4, 5));
//         NavigableSet<Integer> head = compSet.headSet(toElement, inclusive);
//         assertIterableEquals(expected, head);
//     }

    /* ---------- Invalid element type handling ---------- */
//     @Test
//     void headSetInvalidElementType() {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         intSet.addAll(List.of(1, 2, 3));
//         assertThrows(ClassCastException.class, () -> intSet.headSet((Integer) (Object) "string", true), "Calling headSet with an incompatible element type must throw ClassCastException");
//     }

    /* ---------- Null internal set handling (reflection) ---------- */
//     @Test
//     void headSetNullInternalSet() throws Exception {
//         // Construct an instance via the default constructor
//         ConcurrentNavigableSetNullSafe<Integer> broken = new ConcurrentNavigableSetNullSafe<>();
//         // Use reflection to set the private field 'internalSet' to null
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(broken, null);
//         assertThrows(NullPointerException.class, () -> broken.headSet(5, true), "If internalSet is null, headSet should throw NullPointerException");
//     }

    /* ---------- Custom comparator sentinel incompatibility ---------- */
//     @Test
//     void headSetComparatorSentinelIncompatibility() {
//         // Comparator that only knows how to compare Integer values (no handling for null sentinel)
//         Comparator<Integer> intOnlyComparator = (a, b) -> {
//             // Simulate a comparator that throws when either argument is null (sentinel is a non‑null object)
//             if (a == null || b == null) {
//                 throw new ClassCastException("Cannot compare null sentinel with Integer");
//             }
//             return Integer.compare(a, b);
//         };
//         ConcurrentNavigableSetNullSafe<Integer> setWithBadComp = new ConcurrentNavigableSetNullSafe<>(intOnlyComparator);
//         setWithBadComp.addAll(List.of(1, 2, 3));
//         // sentinel
//         setWithBadComp.add(null);
//         assertThrows(ClassCastException.class, () -> setWithBadComp.headSet(null, true), "Comparator that cannot handle the sentinel should cause ClassCastException");
//     }

    /**
     * Translate an internal object back to the public element type.
     */
//     @SuppressWarnings("unchecked")
//     private E unmap(Object o) {
//         return o == SENTINEL ? null : (E) o;
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return originalComparator;
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         Objects.requireNonNull(internalSet, "internalSet is null");
//         return wrapView(internalSet.subSet(map(fromElement), fromInclusive, map(toElement), toInclusive));
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         Objects.requireNonNull(internalSet, "internalSet is null");
//         return wrapView(internalSet.headSet(map(toElement), inclusive));
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         Objects.requireNonNull(internalSet, "internalSet is null");
//         return wrapView(internalSet.tailSet(map(fromElement), inclusive));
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
//     public E first() {
//         Objects.requireNonNull(internalSet, "internalSet is null");
//         return unmap(internalSet.first());
//     }

//     @Override
//     public E last() {
//         Objects.requireNonNull(internalSet, "internalSet is null");
//         return unmap(internalSet.last());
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
        return internalSet.contains(o == null ? SENTINEL : o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         return wrapView(internalSet).iterator();
//     }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size()];
        int i = 0;
        for (E e : this) arr[i++] = e;
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int i = 0;
        for (E e : this) arr[i++] = (T) e;
        if (arr.length > sz)
            arr[sz] = null;
        return arr;
    }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(map(e));
//     }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(o == null ? SENTINEL : o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Set<Object> mapped = new HashSet<>();
        for (Object o : c) mapped.add(o == null ? SENTINEL : o);
        return internalSet.retainAll(mapped);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Set<Object> mapped = new HashSet<>();
        for (Object o : c) mapped.add(o == null ? SENTINEL : o);
        return internalSet.removeAll(mapped);
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

//     @Override
//     public E lower(E e) {
//         Object r = internalSet.lower(map(e));
//         return r == null ? null : unmap(r);
//     }

//     @Override
//     public E floor(E e) {
//         Object r = internalSet.floor(map(e));
//         return r == null ? null : unmap(r);
//     }

//     @Override
//     public E ceiling(E e) {
//         Object r = internalSet.ceiling(map(e));
//         return r == null ? null : unmap(r);
//     }

//     @Override
//     public E higher(E e) {
//         Object r = internalSet.higher(map(e));
//         return r == null ? null : unmap(r);
//     }

//     @Override
//     public E pollFirst() {
//         Object r = internalSet.pollFirst();
//         return r == null ? null : unmap(r);
//     }

//     @Override
//     public E pollLast() {
//         Object r = internalSet.pollLast();
//         return r == null ? null : unmap(r);
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return wrapView(internalSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return descendingSet().iterator();
//     }
}