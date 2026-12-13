package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_headSet_2_Test implements NavigableSet<E> {

    private NavigableSet<String> set;

    /**
     * Sentinel used to represent a real {@code null} element.
     */
    private static final Object SENTINEL = new Object();

    /**
     * The underlying concurrent sorted set storing either real elements or the sentinel.
     */
    private final ConcurrentSkipListSet<Object> internal;

    /**
     * Comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? super E> userComparator;

    /**
     * Wrapper for a {@link SortedSet} view that performs null‑masking.
     */
//     private class NullSafeSortedSet extends AbstractSet<E> implements SortedSet<E> {

        private final SortedSet<Object> delegate;

        NullSafeSortedSet(SortedSet<Object> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Comparator<? super E> comparator() {
//             return ConcurrentNavigableSetNullSafe.this.comparator();
//         }

//         @Override
//         public SortedSet<E> subSet(E fromElement, E toElement) {
//             Objects.requireNonNull(fromElement);
//             Objects.requireNonNull(toElement);
//             return new NullSafeSortedSet(delegate.subSet(maskNull(fromElement), maskNull(toElement)));
//         }

//         @Override
//         public SortedSet<E> headSet(E toElement) {
//             Objects.requireNonNull(toElement);
//             return new NullSafeSortedSet(delegate.headSet(maskNull(toElement)));
//         }

//         @Override
//         public SortedSet<E> tailSet(E fromElement) {
//             Objects.requireNonNull(fromElement);
//             return new NullSafeSortedSet(delegate.tailSet(maskNull(fromElement)));
//         }

//         @Override
//         public E first() {
//             return unmaskNull(delegate.first());
//         }

//         @Override
//         public E last() {
//             return unmaskNull(delegate.last());
//         }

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

        @Override
        public boolean contains(Object o) {
            return delegate.contains(maskNull(o));
        }

//         @Override
//         public boolean add(E e) {
//             return delegate.add(maskNull(e));
//         }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(maskNull(o));
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    /**
     * Wrapper for a {@link NavigableSet} view that performs null‑masking.
     */
//     private class NullSafeNavigableSet extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<Object> delegate;

        NullSafeNavigableSet(NavigableSet<Object> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Comparator<? super E> comparator() {
//             return ConcurrentNavigableSetNullSafe.this.comparator();
//         }

//         @Override
//         public E first() {
//             return unmaskNull(delegate.first());
//         }

//         @Override
//         public E last() {
//             return unmaskNull(delegate.last());
//         }

//         @Override
//         public E lower(E e) {
//             Objects.requireNonNull(e);
//             return unmaskNull(delegate.lower(maskNull(e)));
//         }

//         @Override
//         public E floor(E e) {
//             Objects.requireNonNull(e);
//             return unmaskNull(delegate.floor(maskNull(e)));
//         }

//         @Override
//         public E ceiling(E e) {
//             Objects.requireNonNull(e);
//             return unmaskNull(delegate.ceiling(maskNull(e)));
//         }

//         @Override
//         public E higher(E e) {
//             Objects.requireNonNull(e);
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

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(maskNull(o));
        }

//         @Override
//         public boolean add(E e) {
//             return delegate.add(maskNull(e));
//         }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(maskNull(o));
        }

        @Override
        public void clear() {
            delegate.clear();
        }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             return new NullSafeNavigableSet(delegate.descendingSet());
//         }

//         @Override
//         public Iterator<E> descendingIterator() {
//             return new Iterator<E>() {
// 
//                 private final Iterator<Object> it = delegate.descendingIterator();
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
//         public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//             Objects.requireNonNull(fromElement);
//             Objects.requireNonNull(toElement);
//             return new NullSafeNavigableSet(delegate.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
//         }

//         @Override
//         public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//             Objects.requireNonNull(toElement);
//             return new NullSafeNavigableSet(delegate.headSet(maskNull(toElement), inclusive));
//         }

//         @Override
//         public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//             Objects.requireNonNull(fromElement);
//             return new NullSafeNavigableSet(delegate.tailSet(maskNull(fromElement), inclusive));
//         }

//         @Override
//         public SortedSet<E> subSet(E fromElement, E toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<E> headSet(E toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<E> tailSet(E fromElement) {
//             return tailSet(fromElement, true);
//         }
    }

    private static class NullSafeComparator<E> implements Comparator<Object> {

        private final Comparator<? super E> userComparator;

        NullSafeComparator(Comparator<? super E> userComparator) {
            this.userComparator = userComparator;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            boolean s1 = o1 == SENTINEL;
            boolean s2 = o2 == SENTINEL;
            if (s1 && s2)
                return 0;
            // sentinel (null) is the smallest
            if (s1)
                return -1;
            if (s2)
                return 1;
            if (userComparator != null)
                return userComparator.compare((E) o1, (E) o2);
            else
                return ((Comparable<Object>) o1).compareTo(o2);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination.
        set.clear();
    }

//     private static Stream<Arguments> basicEdgeCaseProvider() {
//         return Stream.of(Arguments.of(3, "[1, 2]", "Set contains {1,2,3,4,5}. Calling headSet(3) (inclusive = false) should return a view containing elements strictly less than 3, i.e. [1,2]."), Arguments.of(4, "[1, 2, 3]", "toElement (4) is present in the set but the call is non‑inclusive, so the returned view must exclude 4 and contain all elements smaller than 4."), Arguments.of(0, "[]", "toElement is smaller than the smallest element in the set. headSet(0) must return an empty view."), Arguments.of(null, "NullPointerException", "The contract of NavigableSet.headSet does not allow a null argument. The null‑safe implementation should throw NPE when null is supplied."), Arguments.of(10, "[1, 2, 3, 4, 5]", "toElement is greater than any element in the set. The whole set should be returned."), Arguments.of(5, "[]", "The underlying set is empty. Any headSet call must return an empty view, regardless of the argument."));
//     }

//     private static Stream<Arguments> comparatorAndTypeCaseProvider() {
//         return Stream.of(Arguments.of(5, "[1, 2, 3, 4]", "Set contains {1,2,3,4,5}. Calling headSet(5) (inclusive = false) should return all elements strictly less than 5, i.e. [1, 2, 3, 4]."), Arguments.of(1, "[]", "Set contains {1,2,3,4,5}. Calling headSet(1) returns an empty view because there are no elements smaller than the smallest element."), Arguments.of(4, "[1, 3]", "Set contains {1,3,5}. toElement 4 is not present; headSet(4) should return elements strictly less than 4 according to natural ordering, i.e. [1, 3]."), Arguments.of("string", "ClassCastException", "Set is a NavigableSet<Integer>. Supplying a non‑compatible type (String) as toElement must cause a ClassCastException."), Arguments.of(3, "[5, 4]", "Set is created with a descending Comparator (5,4,3,2,1). Calling headSet(3) (non‑inclusive) should return elements that are \"less\" than 3 in the descending order, i.e. [5, 4]."), Arguments.of(5, "[]", "Set with descending Comparator. headSet(5) returns an empty view because 5 is the first element in the descending order."), Arguments.of(1, "[5, 4, 3, 2]", "Set with descending Comparator. headSet(1) should return all elements that are \"less\" than 1 in descending order, i.e. the rest of the set [5, 4, 3, 2]."));
//     }

//     private static Stream<Arguments> illegalArgumentCaseProvider() {
//         return Stream.of(Arguments.of(2, "IllegalArgumentException", "A subSet view with bounds [3, true, 7, true] is created from a set containing {1..10}. Calling headSet(2) (which is below the subSet's lower bound) must throw IllegalArgumentException."), Arguments.of(8, "IllegalArgumentException", "Using the same subSet view [3, true, 7, true], calling headSet(8) (which exceeds the subSet's upper bound) must throw IllegalArgumentException."));
//     }

    /**
     * Parses a string representation of an integer list, e.g. "[1, 2, 3]" into a {@link List}.
     */
    private static List<Integer> parseIntegerList(String listString) {
        String trimmed = listString.trim();
        if (trimmed.equals("[]")) {
            return Collections.emptyList();
        }
        // Remove surrounding brackets
        trimmed = trimmed.substring(1, trimmed.length() - 1);
        String[] parts = trimmed.split(",");
        List<Integer> result = new ArrayList<>(parts.length);
        for (String part : parts) {
            result.add(Integer.valueOf(part.trim()));
        }
        return result;
    }

    /**
     * Convert a possibly {@code null} element to the internal representation.
     */
    private Object maskNull(Object e) {
        return e == null ? SENTINEL : e;
    }

//     @Test
//     void headSetExclusiveNaturalOrder() {
//         set.add("apple");
//         set.add("banana");
//         set.add("cherry");
//         // null is the greatest element
//         set.add(null);
//         // exclusive bound
//         SortedSet<String> head = set.headSet("banana");
//         // Expected elements: only "apple"
//         assertEquals(1, head.size());
//         assertTrue(head.contains("apple"));
//         assertFalse(head.contains("banana"));
//         assertFalse(head.contains("cherry"));
//         assertFalse(head.contains(null));
//         // The view must be sorted according to the set's natural order
//         Iterator<String> it = head.iterator();
//         assertEquals("apple", it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void headSetExclusiveWithNullBound() {
//         set.add("alpha");
//         set.add("beta");
//         set.add(null);
//         // According to the contract of {@link NavigableSet#headSet(Object)},
//         // a null bound is not allowed and the null‑safe implementation is expected
//         // to throw a NullPointerException.
//         assertThrows(NullPointerException.class, () -> set.headSet(null));
//     }

//     @Test
//     void headSetExclusiveWithCustomComparator() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         // Use reflection to obtain the (Comparator) constructor – it may be package‑private.
//         try {
//             set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         } catch (Exception e) {
//             fail("Failed to instantiate ConcurrentNavigableSetNullSafe with comparator", e);
//         }
//         // length 4
//         set.add("kiwi");
//         // length 5
//         set.add("apple");
//         // length 6
//         set.add("banana");
//         // length 0 (smallest)
//         set.add(null);
//         // Exclusive bound "banana" (length 6) should include null, kiwi, apple
//         SortedSet<String> head = set.headSet("banana");
//         assertEquals(3, head.size());
//         assertTrue(head.contains(null));
//         assertTrue(head.contains("kiwi"));
//         assertTrue(head.contains("apple"));
//         assertFalse(head.contains("banana"));
//         // Verify ordering: null, kiwi, apple
//         Iterator<String> it = head.iterator();
//         assertNull(it.next());
//         assertEquals("kiwi", it.next());
//         assertEquals("apple", it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void headSetReflectsModifications() {
//         set.add("alpha");
//         set.add("beta");
//         set.add("gamma");
//         // exclusive, should contain alpha, beta
//         SortedSet<String> head = set.headSet("gamma");
//         // Add a new element that is less than "gamma"
//         set.add("aardvark");
//         // Add an element that is not less than "gamma"
//         set.add("zeta");
//         // The view should now contain the newly added element that satisfies the bound
//         assertEquals(3, head.size());
//         assertTrue(head.contains("aardvark"));
//         assertTrue(head.contains("alpha"));
//         assertTrue(head.contains("beta"));
//         assertFalse(head.contains("gamma"));
//         assertFalse(head.contains("zeta"));
//     }

//     @Test
//     void headSetWithIncompatibleBoundThrowsException() {
//         set.add("one");
//         set.add("two");
//         // The set contains Strings; using an Integer as a bound should fail.
//         assertThrows(ClassCastException.class, () -> set.headSet((String) (Object) 5));
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("basicEdgeCaseProvider")
//     void headSetBasicAndEdgeCases(Integer toElement, String expected, String description) {
//         // Build the set {1,2,3,4,5} unless the test explicitly expects an empty backing set.
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         if (!description.toLowerCase().contains("empty")) {
//             intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         }
//         switch(expected) {
//             case "NullPointerException":
//                 assertThrows(NullPointerException.class, () -> intSet.headSet(toElement), description);
//                 break;
//             case "ClassCastException":
//                 assertThrows(ClassCastException.class, () -> intSet.headSet(toElement), description);
//                 break;
//             case "IllegalArgumentException":
//                 assertThrows(IllegalArgumentException.class, () -> intSet.headSet(toElement), description);
//                 break;
//             default:
//                 List<Integer> expectedList = parseIntegerList(expected);
//                 SortedSet<Integer> head = intSet.headSet(toElement);
//                 assertEquals(expectedList.size(), head.size(), description);
//                 assertIterableEquals(expectedList, head, description);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("comparatorAndTypeCaseProvider")
//     void headSetComparatorAndTypeCases(Object toElement, String expected, String description) {
//         NavigableSet<Integer> intSet;
//         if (description.toLowerCase().contains("descending")) {
//             Comparator<Integer> descending = Comparator.reverseOrder();
//             intSet = new ConcurrentNavigableSetNullSafe<>(descending);
//             intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         } else if (description.toLowerCase().contains("integer set") && description.toLowerCase().contains("string")) {
//             intSet = new ConcurrentNavigableSetNullSafe<>();
//             intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         } else {
//             intSet = new ConcurrentNavigableSetNullSafe<>();
//             intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         }
//         switch(expected) {
//             case "ClassCastException":
//                 assertThrows(ClassCastException.class, () -> intSet.headSet((Integer) toElement), description);
//                 break;
//             case "IllegalArgumentException":
//                 assertThrows(IllegalArgumentException.class, () -> intSet.headSet((Integer) toElement), description);
//                 break;
//             default:
//                 List<Integer> expectedList = parseIntegerList(expected);
//                 @SuppressWarnings("unchecked")
//                 SortedSet<Integer> head = intSet.headSet((Integer) toElement);
//                 assertEquals(expectedList.size(), head.size(), description);
//                 assertIterableEquals(expectedList, head, description);
//         }
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("illegalArgumentCaseProvider")
    void headSetIllegalArgumentScenarios(Integer toElement, String expected, String description) {
        // Build a full set {1..10}
        NavigableSet<Integer> full = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 10; i++) {
            full.add(i);
        }
        // Create the sub‑set view [3, true, 7, true]
        NavigableSet<Integer> sub = full.subSet(3, true, 7, true);
        // Expect IllegalArgumentException for bounds outside the sub‑set's range
        assertThrows(IllegalArgumentException.class, () -> sub.headSet(toElement), description);
    }

    /**
     * Convert the internal representation back to the external element.
     */
//     @SuppressWarnings("unchecked")
//     private E unmaskNull(Object o) {
//         return o == SENTINEL ? null : (E) o;
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public E first() {
//         return unmaskNull(internal.first());
//     }

//     @Override
//     public E last() {
//         return unmaskNull(internal.last());
//     }

//     @Override
//     public E lower(E e) {
//         Objects.requireNonNull(e, "lower bound must not be null");
//         return unmaskNull(internal.lower(maskNull(e)));
//     }

//     @Override
//     public E floor(E e) {
//         Objects.requireNonNull(e, "floor bound must not be null");
//         return unmaskNull(internal.floor(maskNull(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         Objects.requireNonNull(e, "ceiling bound must not be null");
//         return unmaskNull(internal.ceiling(maskNull(e)));
//     }

//     @Override
//     public E higher(E e) {
//         Objects.requireNonNull(e, "higher bound must not be null");
//         return unmaskNull(internal.higher(maskNull(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return unmaskNull(internal.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmaskNull(internal.pollLast());
//     }

    @Override
    public int size() {
        return internal.size();
    }

    @Override
    public boolean isEmpty() {
        return internal.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return internal.contains(maskNull(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internal.iterator();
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
    public Object[] toArray() {
        Object[] raw = internal.toArray();
        Object[] result = new Object[raw.length];
        for (int i = 0; i < raw.length; i++) {
            result[i] = unmaskNull(raw[i]);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        Object[] raw = internal.toArray();
        if (a.length < raw.length) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), raw.length);
        }
        for (int i = 0; i < raw.length; i++) {
            a[i] = (T) unmaskNull(raw[i]);
        }
        if (a.length > raw.length) {
            a[raw.length] = null;
        }
        return a;
    }

//     @Override
//     public boolean add(E e) {
//         return internal.add(maskNull(e));
//     }

    @Override
    public boolean remove(Object o) {
        return internal.remove(maskNull(o));
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            E e = it.next();
            if (!c.contains(e)) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

    @Override
    public void clear() {
        internal.clear();
    }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         // The contract of NavigableSet.headSet(E) forbids a null bound.
//         Objects.requireNonNull(toElement, "headSet bound must not be null");
//         return new NullSafeSortedSet(internal.headSet(maskNull(toElement), false));
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         Objects.requireNonNull(fromElement, "tailSet bound must not be null");
//         return new NullSafeSortedSet(internal.tailSet(maskNull(fromElement), true));
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         Objects.requireNonNull(fromElement, "subSet fromElement must not be null");
//         Objects.requireNonNull(toElement, "subSet toElement must not be null");
//         return new NullSafeNavigableSet(internal.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         Objects.requireNonNull(toElement, "headSet bound must not be null");
//         return new NullSafeNavigableSet(internal.headSet(maskNull(toElement), inclusive));
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         Objects.requireNonNull(fromElement, "tailSet bound must not be null");
//         return new NullSafeNavigableSet(internal.tailSet(maskNull(fromElement), inclusive));
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new NullSafeNavigableSet(internal.descendingSet());
//     }
}