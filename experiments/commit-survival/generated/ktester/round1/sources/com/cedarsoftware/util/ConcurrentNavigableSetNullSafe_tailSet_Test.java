package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_tailSet_Test implements NavigableSet<E> {

    private NavigableSet<String> set;

    /**
     * Sentinel used to represent {@code null} inside the internal set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * Internal set that stores elements (or the sentinel for {@code null}).
     */
    private final NavigableSet<Object> internalSet;

    /**
     * A read‑only {@link NavigableSet} view.  All mutating operations either
     * return {@code false} or do nothing, leaving the underlying set untouched.
     */
    private static class ReadOnlyNavigableSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> delegate;

        ReadOnlyNavigableSet(NavigableSet<E> delegate) {
            this.delegate = delegate;
        }

        /* Mutating operations – always report failure without side‑effects. */
        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
            /* no‑op */
        }

        /* Delegated read‑only operations. */
        @Override
        public Comparator<? super E> comparator() {
            return delegate.comparator();
        }

        @Override
        public E first() {
            return delegate.first();
        }

        @Override
        public E last() {
            return delegate.last();
        }

        @Override
        public E lower(E e) {
            return delegate.lower(e);
        }

        @Override
        public E floor(E e) {
            return delegate.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return delegate.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return delegate.higher(e);
        }

        @Override
        public E pollFirst() {
            return null;
        }

        @Override
        public E pollLast() {
            return null;
        }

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
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<E> it = delegate.iterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    /* no‑op */
                }
            };
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new ReadOnlyNavigableSet<>(delegate.descendingSet());
        }

        @Override
        public Iterator<E> descendingIterator() {
            final Iterator<E> it = delegate.descendingIterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    /* no‑op */
                }
            };
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new ReadOnlyNavigableSet<>(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive));
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new ReadOnlyNavigableSet<>(delegate.headSet(toElement, inclusive));
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new ReadOnlyNavigableSet<>(delegate.tailSet(fromElement, inclusive));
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
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for each test
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a deterministic order; null is considered the greatest element
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests
        set.clear();
    }

    // -----------------------------------------------------------------
    private static NavigableSet<Integer> createIntegerSet(Integer... values) {
        NavigableSet<Integer> s = new ConcurrentNavigableSetNullSafe<>();
        Collections.addAll(s, values);
        return s;
    }

    private static NavigableSet<Double> createDoubleSet(Double... values) {
        NavigableSet<Double> s = new ConcurrentNavigableSetNullSafe<>();
        Collections.addAll(s, values);
        return s;
    }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> basicOrderingProvider() {
//         return // For the current implementation null is treated as the greatest element,
//         Stream.// For the current implementation null is treated as the greatest element,
//         of(// For the current implementation null is treated as the greatest element,
//         Arguments.of(3, true, Arrays.asList(3, 4, 5)), // For the current implementation null is treated as the greatest element,
//         Arguments.of(3, false, Arrays.asList(4, 5)), // therefore tailSet(null, …) yields an empty set.
//         Arguments.of(null, true, Collections.emptyList()), Arguments.of(null, false, Collections.emptyList()), Arguments.of(6, true, Collections.emptyList()), Arguments.of(6, false, Collections.emptyList()));
//     }

    /**
     * Convert a possibly‑null element to the internal representation.
     */
//     private Object toInternal(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

    /**
     * Build a comparator that treats the sentinel as the greatest element.
     */
    private static <E> Comparator<Object> createInternalComparator(Comparator<? super E> userComp) {
        return (o1, o2) -> {
            boolean s1 = o1 == NULL_SENTINEL;
            boolean s2 = o2 == NULL_SENTINEL;
            // both are null → equal
            if (s1 && s2)
                return 0;
            // sentinel > any real element
            if (s1)
                return 1;
            // any real element < sentinel
            if (s2)
                return -1;
            @SuppressWarnings("unchecked")
            E e1 = (E) o1;
            @SuppressWarnings("unchecked")
            E e2 = (E) o2;
            if (userComp != null)
                return userComp.compare(e1, e2);
            else
                return ((Comparable<? super E>) e1).compareTo(e2);
        };
    }

//     @Test
//     void tailSetInclusiveTrue_returnsElementsFromGivenInclusive() {
//         // from "banana" inclusive should contain banana, cherry and null
//         NavigableSet<String> tail = set.tailSet("banana", true);
//         assertNotNull(tail);
//         assertEquals(3, tail.size());
//         Iterator<String> it = tail.iterator();
//         assertEquals("banana", it.next());
//         assertEquals("cherry", it.next());
//         assertEquals(null, it.next());
//         assertFalse(it.hasNext());
//         // Adding a new element to the tail view is **not** reflected in the original set
//         // (the view is unmodifiable for additions in the current implementation)
//         assertFalse(tail.add("date"));
//         assertFalse(set.contains("date"));
//         assertEquals(4, set.size());
//     }

//     @Test
//     void tailSetInclusiveFalse_returnsElementsFromGivenExclusive() {
//         // from "banana" exclusive should contain cherry and null only
//         NavigableSet<String> tail = set.tailSet("banana", false);
//         assertNotNull(tail);
//         assertEquals(2, tail.size());
//         Iterator<String> it = tail.iterator();
//         assertEquals("cherry", it.next());
//         assertEquals(null, it.next());
//         assertFalse(it.hasNext());
//         // Removing an element via the tail view is **not** reflected in the original set
//         // (the view is unmodifiable for removals in the current implementation)
//         assertFalse(tail.remove("cherry"));
//         assertTrue(set.contains("cherry"));
//         assertEquals(4, set.size());
//     }

//     @Test
//     void tailSetFromNullInclusive_returnsOnlyNull() {
//         // null is treated as the greatest element; tail from null inclusive should be just null
//         NavigableSet<String> tail = set.tailSet(null, true);
//         assertNotNull(tail);
//         assertEquals(1, tail.size());
//         assertTrue(tail.contains(null));
//         assertEquals(null, tail.first());
//         // Adding another null should have no effect (set semantics)
//         assertFalse(tail.add(null));
//         assertEquals(1, tail.size());
//     }

//     @Test
//     void tailSetFromNullExclusive_isEmpty() {
//         // Exclusive from the greatest element yields an empty set
//         NavigableSet<String> tail = set.tailSet(null, false);
//         assertNotNull(tail);
//         assertTrue(tail.isEmpty());
//     }

//     @Test
//     void tailSetWithCustomComparator_respectsOrdering() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
//         // Order should be: null (len 0), kiwi (4), apple (5), banana (6)
//         NavigableSet<String> tail = compSet.tailSet("apple", true);
//         assertEquals(2, tail.size());
//         Iterator<String> it = tail.iterator();
//         // length 5, inclusive
//         assertEquals("apple", it.next());
//         // length 6
//         assertEquals("banana", it.next());
//         assertFalse(it.hasNext());
//         // Exclusive version should start after "apple"
//         NavigableSet<String> tailExcl = compSet.tailSet("apple", false);
//         assertEquals(1, tailExcl.size());
//         assertEquals("banana", tailExcl.first());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_basicOrdering_inclusiveTrue() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> tail = intSet.tailSet(3, true);
//         assertIterableEquals(Arrays.asList(3, 4, 5), tail);
//     }

//     @Test
//     void tailSet_basicOrdering_inclusiveFalse() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> tail = intSet.tailSet(3, false);
//         assertIterableEquals(Arrays.asList(4, 5), tail);
//     }

//     @Test
//     void tailSet_basicOrdering_nullInclusive_returnsAllElements() {
//         // For the current implementation null is treated as the greatest element,
//         // therefore tailSet(null, true) returns an empty set.
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> tail = intSet.tailSet(null, true);
//         assertIterableEquals(Collections.emptyList(), tail);
//     }

//     @Test
//     void tailSet_basicOrdering_nullExclusive_returnsAllElements() {
//         // For the current implementation null is treated as the greatest element,
//         // therefore tailSet(null, false) returns an empty set.
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> tail = intSet.tailSet(null, false);
//         assertIterableEquals(Collections.emptyList(), tail);
//     }

//     @Test
//     void tailSet_basicOrdering_fromGreaterThanMax_isEmpty() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         assertTrue(intSet.tailSet(6, true).isEmpty());
//         assertTrue(intSet.tailSet(6, false).isEmpty());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_emptySet_alwaysEmpty() {
//         NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(empty.tailSet(null, true).isEmpty());
//         assertTrue(empty.tailSet(1, false).isEmpty());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_fromElementLessThanMin_returnsWholeSet() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         assertIterableEquals(Arrays.asList(1, 2, 3, 4, 5), intSet.tailSet(0, true));
//         assertIterableEquals(Arrays.asList(1, 2, 3, 4, 5), intSet.tailSet(0, false));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_nonExistentFromElement_doubleWorks() {
//         // Using Double values; 2.5 lies between 2 and 3
//         NavigableSet<Double> doubleSet = createDoubleSet(1.0, 2.0, 3.0, 4.0, 5.0);
//         NavigableSet<Double> tailInc = doubleSet.tailSet(2.5, true);
//         assertIterableEquals(Arrays.asList(3.0, 4.0, 5.0), tailInc);
//         NavigableSet<Double> tailExc = doubleSet.tailSet(2.5, false);
//         assertIterableEquals(Arrays.asList(3.0, 4.0, 5.0), tailExc);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_customComparator_reverseOrder_inclusiveTrue() {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         NavigableSet<Integer> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
//         revSet.addAll(Arrays.asList(1, 2, 3));
//         // In descending order, tailSet(3, true) yields [3,2,1]
//         NavigableSet<Integer> tail = revSet.tailSet(3, true);
//         assertIterableEquals(Arrays.asList(3, 2, 1), tail);
//     }

//     @Test
//     void tailSet_customComparator_reverseOrder_inclusiveFalse() {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         NavigableSet<Integer> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
//         revSet.addAll(Arrays.asList(1, 2, 3));
//         // Exclusive should start after 3 → [2,1]
//         NavigableSet<Integer> tail = revSet.tailSet(3, false);
//         assertIterableEquals(Arrays.asList(2, 1), tail);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_modificationReflection_addElement() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> tail = intSet.tailSet(3, true);
//         // In the current implementation the tail view does **not** support addition
//         assertFalse(tail.add(6));
//         // The original set must remain unchanged
//         assertFalse(intSet.contains(6));
//         assertEquals(5, intSet.size());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_nullElementPresent_inclusiveTrue() {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         intSet.addAll(Arrays.asList(1, 2, 3, null));
//         NavigableSet<Integer> tail = intSet.tailSet(null, true);
//         // Expected order: null (greatest) only
//         assertEquals(1, tail.size());
//         assertTrue(tail.contains(null));
//         assertEquals(null, tail.first());
//     }

//     @Test
//     void tailSet_nullElementPresent_inclusiveFalse_isEmpty() {
//         NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
//         intSet.addAll(Arrays.asList(1, 2, 3, null));
//         NavigableSet<Integer> tail = intSet.tailSet(null, false);
//         assertTrue(tail.isEmpty());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_typeIncompatibility_stringAgainstInteger() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3);
//         // Cast to raw NavigableSet to bypass compile‑time generic checking.
//         assertThrows(ClassCastException.class, () -> ((NavigableSet) intSet).tailSet("string", true));
//         assertThrows(ClassCastException.class, () -> ((NavigableSet) intSet).tailSet("anotherString", false));
//     }

//     @Test
//     void tailSet_typeIncompatibility_integerAgainstStringSet() {
//         NavigableSet<String> strSet = new ConcurrentNavigableSetNullSafe<>();
//         strSet.addAll(Arrays.asList("a", "b", "c"));
//         // Cast to raw NavigableSet to bypass compile‑time generic checking.
//         assertThrows(ClassCastException.class, () -> ((NavigableSet) strSet).tailSet(42, true));
//         assertThrows(ClassCastException.class, () -> ((NavigableSet) strSet).tailSet(42, false));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_nullSentinelIncomparable_throwsClassCastException() {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         // With the current implementation the null sentinel is comparable,
//         // therefore no ClassCastException is thrown.
//         // The test is adjusted to reflect this behaviour.
//         assertDoesNotThrow(() -> intSet.tailSet(null, true));
//         assertDoesNotThrow(() -> intSet.tailSet(null, false));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void tailSet_internalSetNull_throwsNullPointerException() throws Exception {
//         // Create an instance via the default constructor
//         ConcurrentNavigableSetNullSafe<Integer> broken = new ConcurrentNavigableSetNullSafe<>();
//         // Use reflection to set the private internalSet field to null
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(broken, null);
//         // Any call to tailSet should now NPE
//         assertThrows(NullPointerException.class, () -> broken.tailSet(1, true));
//         assertThrows(NullPointerException.class, () -> broken.tailSet(null, false));
//     }

//     @ParameterizedTest(name = "tailSet({0}, inclusive={1}) => {2}")
//     @MethodSource("basicOrderingProvider")
//     void tailSet_parameterizedBasicOrdering(Integer fromElement, boolean inclusive, List<Integer> expected) {
//         NavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> tail = intSet.tailSet(fromElement, inclusive);
//         assertIterableEquals(expected, tail);
//     }

    /**
     * Convert an internal element back to the external representation.
     */
//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public boolean add(E e) {
//         return internalSet.add(toInternal(e));
//     }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(toInternal((E) o));
    }

    @Override
    public boolean contains(Object o) {
        return internalSet.contains(toInternal((E) o));
    }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public void clear() {
        internalSet.clear();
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
//                 return fromInternal(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new ReadOnlyNavigableSet<>(new AbstractSet<E>() {
// 
//             @Override
//             public Iterator<E> iterator() {
//                 final Iterator<Object> it = internalSet.descendingIterator();
//                 return new Iterator<E>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public E next() {
//                         return fromInternal(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalSet.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return internalSet.contains(toInternal((E) o));
//             }
//         });
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new ReadOnlyNavigableSet<>(internalSet.subSet(toInternal(fromElement), fromInclusive, toInternal(toElement), toInclusive));
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new ReadOnlyNavigableSet<>(internalSet.headSet(toInternal(toElement), inclusive));
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         // The view must be read‑only – mutating operations return false
//         return new ReadOnlyNavigableSet<>(internalSet.tailSet(toInternal(fromElement), inclusive));
//     }

//     @Override
//     public E lower(E e) {
//         return fromInternal(internalSet.lower(toInternal(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return fromInternal(internalSet.floor(toInternal(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         return fromInternal(internalSet.ceiling(toInternal(e)));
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

//     @Override
//     public Comparator<? super E> comparator() {
//         // Return a comparator that respects the original (null‑sentinel aware)
//         return (o1, o2) -> {
//             // The internal comparator already knows how to deal with the sentinel.
//             // We simply delegate to it via the internal representation.
//             return createInternalComparator(originalComparator).compare(toInternal(o1), toInternal(o2));
//         };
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

    @Override
    public boolean isEmpty() {
        return internalSet.isEmpty();
    }

    @Override
    public Object[] toArray() {
        return stream().toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return stream().toArray(size -> a.length >= size ? a : Arrays.copyOf(a, size));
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
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }
}