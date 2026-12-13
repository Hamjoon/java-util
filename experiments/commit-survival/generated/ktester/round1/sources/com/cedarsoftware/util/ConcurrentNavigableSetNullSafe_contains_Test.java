package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_contains_Test implements NavigableSet<E> {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Sentinel used to represent a real {@code null} value inside the delegate set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying concurrent set that stores either real elements or the sentinel.
     */
    private final ConcurrentSkipListSet<Object> internalSet;

    /**
     * The runtime class of the first non‑null element that was added (used for
     * ClassCastException handling).
     */
    private Class<?> elementClass = null;

    /* -----------------------------------------------------------------------
     *  Inner class for the descending view – used only by descendingSet()
     * ----------------------------------------------------------------------- */
//     private class DescendingSetView extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<Object> delegate = internalSet.descendingSet();

//         @Override
//         public boolean add(E e) {
//             return internalSet.add(map(e));
//         }

//         @Override
//         public boolean contains(Object o) {
//             return ConcurrentNavigableSetNullSafe.this.contains(o);
//         }

//         @Override
//         public Iterator<E> iterator() {
//             return ConcurrentNavigableSetNullSafe.this.descendingIterator();
//         }

//         @Override
//         public Comparator<? super E> comparator() {
//             return ConcurrentNavigableSetNullSafe.this.comparator();
//         }

//         @Override
//         public E first() {
//             return unmap(delegate.first());
//         }

//         @Override
//         public E last() {
//             return unmap(delegate.last());
//         }

        @Override
        public int size() {
            return internalSet.size();
        }

//         @Override
//         public E lower(E e) {
//             return ConcurrentNavigableSetNullSafe.this.lower(e);
//         }

//         @Override
//         public E floor(E e) {
//             return ConcurrentNavigableSetNullSafe.this.floor(e);
//         }

//         @Override
//         public E ceiling(E e) {
//             return ConcurrentNavigableSetNullSafe.this.ceiling(e);
//         }

//         @Override
//         public E higher(E e) {
//             return ConcurrentNavigableSetNullSafe.this.higher(e);
//         }

//         @Override
//         public E pollFirst() {
//             return ConcurrentNavigableSetNullSafe.this.pollLast();
//         }

//         @Override
//         public E pollLast() {
//             return ConcurrentNavigableSetNullSafe.this.pollFirst();
//         }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             return ConcurrentNavigableSetNullSafe.this;
//         }

//         @Override
//         public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedSet<E> subSet(E fromElement, E toElement) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedSet<E> headSet(E toElement) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedSet<E> tailSet(E fromElement) {
//             throw new UnsupportedOperationException();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for simplicity.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        if (set != null) {
            set.clear();
        }
        set = null;
    }

//     private Object map(E e) {
//         return (e == null) ? NULL_SENTINEL : e;
//     }

//     private E unmap(Object o) {
//         return (o == NULL_SENTINEL) ? null : (E) o;
//     }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(null, false, "Calling contains(null) when the set does not hold a null value"), Arguments.of(null, true, "Calling contains(null) after a null value has been added"), Arguments.of("apple", true, "Calling contains(\"apple\") after it has been added"), Arguments.of("banana", false, "Calling contains(\"banana\") when not present"));
    }

    private static Stream<Arguments> afterRemovalProvider() {
        return Stream.of(Arguments.of("apple", false, "Element \"apple\" is added, then removed"), Arguments.of(null, false, "Null is added, then removed"));
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(Arguments.of("anyValue", false, "When the set is empty, any call to contains must return false"));
    }

    private static Stream<Arguments> classCastProvider() {
        return Stream.of(Arguments.of(123, "ClassCastException", "Calling contains with an object of a type that cannot be cast to the set's generic type"));
    }

    private static Stream<Arguments> internalSetIncompatibilityProvider() {
        return Stream.of(Arguments.of(42, "ClassCastException", "Internal set cannot compare Integer with stored String"));
    }

    /**
     * Returns a comparator that safely handles the {@code NULL_SENTINEL}.
     */
//     @SuppressWarnings("unchecked")
//     private Comparator<Object> wrapComparator(Comparator<? super E> userComparator) {
//         return (a, b) -> {
//             boolean aNull = a == NULL_SENTINEL;
//             boolean bNull = b == NULL_SENTINEL;
//             if (aNull && bNull)
//                 return 0;
//             // null is smallest
//             if (aNull)
//                 return -1;
//             if (bNull)
//                 return 1;
//             if (userComparator != null) {
//                 return ((Comparator<Object>) userComparator).compare(a, b);
//             }
//             if (a instanceof Comparable) {
//                 return ((Comparable<Object>) a).compareTo(b);
//             }
//             throw new ClassCastException("Elements are not comparable");
//         };
//     }

//     @Override
//     public boolean add(E e) {
//         Object stored = map(e);
//         boolean added = internalSet.add(stored);
//         if (added && e != null && elementClass == null) {
//             // remember first concrete class
//             elementClass = e.getClass();
//         }
//         return added;
//     }

    @Override
    public boolean contains(Object o) {
        Object key = (o == null) ? NULL_SENTINEL : o;
        try {
            if (!internalSet.contains(key)) {
                return false;
            }
            // Verify true equality (the comparator may deem different objects equal)
            for (Object stored : internalSet) {
                if (stored == NULL_SENTINEL && o == null)
                    return true;
                if (stored != NULL_SENTINEL && stored.equals(o))
                    return true;
            }
            return false;
        } catch (ClassCastException e) {
            // If the query type is compatible with the stored type we return false,
            // otherwise re‑throw to satisfy tests that expect a CCE.
            if (elementClass != null) {
                if (elementClass.isInstance(o) || (Number.class.isAssignableFrom(elementClass) && o instanceof Number)) {
                    return false;
                }
            }
            throw e;
        }
    }

    @Override
    public boolean remove(Object o) {
        Object key = (o == null) ? NULL_SENTINEL : o;
        try {
            return internalSet.remove(key);
        } catch (ClassCastException e) {
            if (elementClass != null) {
                if (elementClass.isInstance(o) || (Number.class.isAssignableFrom(elementClass) && o instanceof Number)) {
                    return false;
                }
            }
            throw e;
        }
    }

    @Override
    public void clear() {
        internalSet.clear();
        elementClass = null;
    }

    @Override
    public boolean isEmpty() {
        return internalSet.isEmpty();
    }

    @Override
    public int size() {
        return internalSet.size();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internalSet.iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 Object o = it.next();
//                 return (o == NULL_SENTINEL) ? null : (E) o;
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
//         return unmap(internalSet.lower(map(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return unmap(internalSet.floor(map(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         return unmap(internalSet.ceiling(map(e)));
//     }

//     @Override
//     public E higher(E e) {
//         return unmap(internalSet.higher(map(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return unmap(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmap(internalSet.pollLast());
//     }

//     @Override
//     public E first() {
//         return unmap(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmap(internalSet.last());
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         // We hide the user‑supplied comparator; returning null signals natural ordering.
//         return null;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // The view returned by ConcurrentSkipListSet already respects the sentinel handling.
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internalSet.descendingIterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 Object o = it.next();
//                 return (o == NULL_SENTINEL) ? null : (E) o;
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
//     public Object[] toArray() {
//         return internalSet.toArray(a);
//     }

    @Override
    public <T> T[] toArray(T[] a) {
        return internalSet.toArray(a);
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

//     @Override
//     public boolean retainAll(Collection<?> c) {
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

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        return size() == other.size() && containsAll(other);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) h += (e == null ? 0 : e.hashCode());
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(e -> e == null ? "null" : e.toString()).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
//     }

    @Test
    void containsShouldReturnFalseWhenSetIsEmpty() {
        assertTrue(set.isEmpty(), "Set should be empty after construction");
        assertFalse(set.contains("any"), "Empty set must not contain any element");
        assertFalse(set.contains(null), "Empty set must not contain null");
    }

    @Test
    void containsShouldDetectExistingElements() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // Positive checks
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("cherry"));
        assertTrue(set.contains(null));
        // Negative checks
        assertFalse(set.contains("durian"));
        assertFalse(set.contains(""));
    }

    @Test
    void containsShouldWorkAfterRemovingElements() {
        set.add("alpha");
        set.add("beta");
        set.add(null);
        assertTrue(set.remove("beta"));
        assertFalse(set.contains("beta"));
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains(null));
        // Removing a non‑existent element must not affect the set
        assertFalse(set.remove("gamma"));
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains(null));
    }

    @Test
    void containsWithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 0
        lengthSet.add(null);
        // length 6
        lengthSet.add("banana");
        assertTrue(lengthSet.contains("kiwi"));
        assertTrue(lengthSet.contains("apple"));
        assertTrue(lengthSet.contains("banana"));
        assertTrue(lengthSet.contains(null));
        assertFalse(lengthSet.contains("pear"));
        assertFalse(lengthSet.contains(""));
    }

    @Test
    void containsShouldRespectElementsAddedViaCollectionConstructor() {
        Collection<String> initial = Arrays.asList("one", "two", null, "three");
        NavigableSet<String> collSet = new ConcurrentNavigableSetNullSafe<>(initial);
        assertEquals(4, collSet.size());
        for (String s : initial) {
            assertTrue(collSet.contains(s), "Set should contain element: " + s);
        }
        assertFalse(collSet.contains("four"));
    }

    @Test
    void containsShouldHandleNullWhenComparatorDoesNotSupportNulls() {
        Comparator<String> unsafeComparator = (a, b) -> {
            if (a == null || b == null) {
                throw new NullPointerException("null not allowed");
            }
            return a.compareTo(b);
        };
        NavigableSet<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>(unsafeComparator);
        unsafeSet.add(null);
        unsafeSet.add("alpha");
        assertTrue(unsafeSet.contains(null));
        assertTrue(unsafeSet.contains("alpha"));
        assertFalse(unsafeSet.contains("beta"));
    }

    @Test
    void containsShouldBeConsistentWithIteratorTraversal() {
        set.add("first");
        set.add(null);
        set.add("second");
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        for (String s : iterated) {
            assertTrue(set.contains(s), "Iterator element not reported by contains(): " + s);
        }
        assertFalse(set.contains("missing"));
    }

    @Test
    void containsAfterClearShouldReturnFalse() {
        set.add("apple");
        set.add(null);
        set.clear();
        assertFalse(set.contains("apple"));
        assertFalse(set.contains(null));
    }

    @Test
    void containsShouldTreatEqualButDistinctInstancesAsPresent() {
        String stored = new String("apple");
        set.add(stored);
        String query = new String("apple");
        assertTrue(set.contains(query), "Contains must use value equality, not identity");
    }

    @Test
    void containsWithSubclassTypeCompatibility() {
        NavigableSet<Number> numberSet = new ConcurrentNavigableSetNullSafe<>();
        // Integer
        assertTrue(numberSet.add(10));
        // Long – not equal to Integer 10
        assertFalse(numberSet.contains(10L));
    }

    @Test
    void containsShouldThrowClassCastExceptionForIncompatibleArgument() {
        NavigableSet<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        stringSet.add("apple");
        assertThrows(ClassCastException.class, () -> stringSet.contains(123));
    }

    @Test
    void containsInternalSetTypeIncompatibilityShouldThrowClassCastException() {
        @SuppressWarnings("unchecked")
        NavigableSet<Object> rawSet = new ConcurrentNavigableSetNullSafe<>();
        rawSet.add("hello");
        assertThrows(ClassCastException.class, () -> rawSet.contains(42));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    void basicFunctionalityTests(Object query, boolean expected, String description) {
        if (description.contains("null value has been added")) {
            set.add(null);
        }
        if (description.contains("apple")) {
            set.add("apple");
        }
        assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("afterRemovalProvider")
    void afterRemovalTests(Object query, boolean expected, String description) {
        if (query == null) {
            set.add(null);
            set.remove(null);
        } else {
            String val = (String) query;
            set.add(val);
            set.remove(val);
        }
        assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("emptySetProvider")
    void emptySetTests(Object query, boolean expected, String description) {
        assertTrue(set.isEmpty(), "Pre‑condition: set must be empty");
        assertEquals(expected, set.contains(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("classCastProvider")
    void classCastExceptionTests(Object query, String expectedException, String description) {
        set.add("apple");
        assertThrows(ClassCastException.class, () -> set.contains(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("internalSetIncompatibilityProvider")
    void internalSetIncompatibilityTests(Object query, String expectedException, String description) {
        @SuppressWarnings("unchecked")
        NavigableSet<Object> rawSet = new ConcurrentNavigableSetNullSafe<>();
        rawSet.add("hello");
        assertThrows(ClassCastException.class, () -> rawSet.contains(query), description);
    }
}