import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingSet_Test {

    private NavigableSet<String> set;

    /**
     * Sentinel used to represent a {@code null} element inside the delegate set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? extends Math.Math.E> originalComparator;

    /**
     * The backing set that stores either real elements or the sentinel for {@code null}.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * True if this instance is a descending view of another set.
     */
    private final boolean descendingView;

    /**
     * Cached reversed comparator for descending views (null for natural ordering).
     */
//     private final Comparator<? extends Math.Math.E> reversedComparator;

//     class SpliteratorAdapter<T> implements Spliterator<Math.Math.E> {

//         private final com.cedarsoftware.util.Spliterator<T> delegate;

        SpliteratorAdapter(Spliterator<T> delegate) {
            this.delegate = delegate;
        }

        @Override
        public long estimateSize() {
            return delegate.estimateSize();
        }

        @Override
        public int characteristics() {
            return delegate.characteristics();
        }

//         @Override
//         public boolean tryAdvance(Consumer<? extends Math.Math.E> action) {
//             return delegate.tryAdvance(o -> action.accept(mapFromSentinel(o)));
//         }

//         @Override
//         public Spliterator<Math.Math.E> trySplit() {
//             Spliterator<T> split = delegate.trySplit();
//             return split == null ? null : new SpliteratorAdapter<>(split);
//         }

//         @Override
//         public boolean tryAdvance(Consumer<? extends java.lang.Math.E> action) {
//             return delegate.tryAdvance(o -> action.accept(mapFromSentinel(o)));
//         }
    }

//     class SpliteratorAdapter<T> implements Spliterator<java.lang.Math.E> {

        private final com.cedarsoftware.util.Spliterator<T> delegate;

        SpliteratorAdapter(Spliterator<T> delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean tryAdvance(Consumer<? extends java.lang.Math.E> action) {
            return delegate.tryAdvance(o -> action.accept(mapFromSentinel(o)));
        }

        @Override
        public com.cedarsoftware.util.Spliterator<java.lang.Math.E> trySplit() {
            Spliterator<T> split = delegate.trySplit();
            return split == null ? null : new SpliteratorAdapter<>(split);
        }

        @Override
        public long estimateSize() {
            return delegate.estimateSize();
        }

        @Override
        public int characteristics() {
            return delegate.characteristics();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // natural ordering constructor
//         set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        set.clear();
    }

    /**
     * ---------------------------------------------------------------------
     */
//     private Comparator<Object> createInternalComparator(Comparator<? extends Math.Math.E> userComparator) {
//         return (o1, o2) -> {
//             java.lang.Math.E e1 = (o1 == NULL_SENTINEL) ? null : ((java.lang.Math.E) (o1));
//             java.lang.Math.E e2 = (o2 == NULL_SENTINEL) ? null : ((java.lang.Math.E) (o2));
//             if (userComparator != null) {
//                 return userComparator.compare(e1, e2);
//             }
//             // ----- natural ordering (null is considered greatest) -----
//             if (e1 == null) {
//                 // null > any non‑null
//                 return e2 == null ? 0 : 1;
//             }
//             if (e2 == null) {
//                 // any non‑null < null
//                 return -1;
//             }
//             @SuppressWarnings("unchecked")
//             Comparable<Object> c1 = ((Comparable<Object>) (e1));
//             return c1.compareTo(e2);
//         };
//     }

    /**
     * ---------------------------------------------------------------------
     */
    private Object mapToSentinel(Object o) {
        return o == null ? NULL_SENTINEL : o;
    }

    @Test
    void descendingSetShouldReturnElementsInReverseNaturalOrder() {
        // Given: a set with natural ordering containing null
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        // null is allowed
        assertTrue(set.add(null));
        // When: obtaining the descending view
        NavigableSet<String> descending = set.descendingSet();
        // Then: iterator should return elements in reverse order, null being the greatest element
        Iterator<String> it = descending.iterator();
        assertEquals(null, it.next());
        assertEquals("cherry", it.next());
        assertEquals("banana", it.next());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
        // The descending set should report the same size
        assertEquals(set.size(), descending.size());
        // And it should be a live view – removing from the descending set removes from the original
        assertTrue(descending.remove("banana"));
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
    }

//     @Test
//     void descendingSetShouldRespectCustomComparator() {
//         // Given: a set ordered by length (null considered length 0)
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         assertTrue(lengthSet.add(null));
//         assertTrue(lengthSet.add("kiwi"));
//         assertTrue(lengthSet.add("apple"));
//         assertTrue(lengthSet.add("banana"));
//         // When: obtaining the descending view
//         NavigableSet<String> descending = lengthSet.descendingSet();
//         // Then: iterator should return elements in reverse of the length order
//         Iterator<String> it = descending.iterator();
//         // longest
//         assertEquals("banana", it.next());
//         // next longest
//         assertEquals("apple", it.next());
//         // next
//         assertEquals("kiwi", it.next());
//         // shortest (null)
//         assertEquals(null, it.next());
//         assertFalse(it.hasNext());
//         // Verify that navigation methods honor the reversed ordering
//         assertEquals("apple", descending.lower("banana"));
//         assertEquals("banana", descending.higher("apple"));
//     }

    @Test
    void descendingSetIsLiveAndBidirectional() {
        // Given: a set with a few elements
        set.add("a");
        set.add("b");
        set.add("c");
        NavigableSet<String> descending = set.descendingSet();
        // When: we add a new element via the original set
        set.add("d");
        // Then: the descending view reflects the addition
        assertTrue(descending.contains("d"));
        // In descending order, the greatest element is first
        assertEquals("d", descending.first());
        // When: we add via the descending view
        descending.add("e");
        // Then: the original set also sees the new element
        assertTrue(set.contains("e"));
        // In natural order, "e" is the greatest
        assertEquals("e", set.last());
    }

    /**
     * Verify that the descending view returns a *different* instance,
     * but that both share the same underlying {@code internalSet} (as a
     * descending view of the original internal set).
     */
//     @Test
//     void descendingSetIsDistinctInstanceWithCorrectInternalSet() throws Exception {
//         // Given a set with some elements
//         set.add("x");
//         set.add("y");
//         set.add("z");
//         // When we obtain the descending view
//         NavigableSet<String> descending = set.descendingSet();
//         // Then the view must be a different object
//         assertNotSame(set, descending, "descendingSet() should return a new view instance");
//         // Use reflection to fetch the private 'internalSet' field from both objects
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> originalInternal = (NavigableSet<Object>) internalField.get(set);
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> descendingInternal = (NavigableSet<Object>) internalField.get(descending);
//         // The descending internal set must be the descending view of the original internal set
//         assertSame(originalInternal.descendingSet(), descendingInternal, "The descending view should wrap originalInternal.descendingSet()");
//     }

    /**
     * The contract of {@link NavigableSet#descendingSet()} states that
     * {@code comparator()} of the descending view must impose the reverse
     * ordering of the original set's comparator (or {@code null} for natural order).
     *
     * This test checks that behaviour for both natural ordering and a custom comparator.
     */
//     @ParameterizedTest
//     @ValueSource(strings = { "natural", "custom" })
//     void descendingSetComparatorBehaviour(String mode) {
//         NavigableSet<String> original;
//         Comparator<String> originalComparator = null;
//         if ("custom".equals(mode)) {
//             // Custom comparator: reverse alphabetical order (null is considered smallest)
//             originalComparator = Comparator.nullsFirst(Comparator.reverseOrder());
//             original = new ConcurrentNavigableSetNullSafe<>(originalComparator);
//         } else {
//             // Natural ordering (no comparator supplied)
//             original = new ConcurrentNavigableSetNullSafe<>();
//         }
//         // Populate with distinct values (including null for the custom case)
//         original.add("a");
//         original.add("b");
//         original.add("c");
//         if (originalComparator != null) {
//             original.add(null);
//         }
//         NavigableSet<String> descending = original.descendingSet();
//         Comparator<? super String> descendingComparator = descending.comparator();
//         if ("natural".equals(mode)) {
//             // For natural ordering the descending set's comparator should be null
//             assertNull(descendingComparator, "Descending view of a naturally ordered set should report a null comparator");
//         } else {
//             // For a custom comparator the descending comparator must reverse the original ordering
//             assertNotNull(descendingComparator, "Descending comparator must not be null for custom ordering");
//             List<String> sample = Arrays.asList(null, "c", "b", "a");
//             for (String x : sample) {
//                 for (String y : sample) {
//                     int originalResult = originalComparator.compare(x, y);
//                     int descendingResult = descendingComparator.compare(x, y);
//                     assertEquals(-originalResult, descendingResult, String.format("Comparator reversal failed for pair (%s, %s)", x, y));
//                 }
//             }
//         }
//     }

    /**
     * Ensure that iterator remove on the descending view works correctly and
     * updates the original set. This also implicitly checks that the descending
     * view's iterator respects the reversed order.
     */
    @Test
    void iteratorRemoveFromDescendingViewAffectsOriginalSet() {
        // Given a set with known order
        set.add("one");
        set.add("two");
        set.add("three");
        NavigableSet<String> descending = set.descendingSet();
        // The iterator should start with the greatest element ("three")
        Iterator<String> it = descending.iterator();
        assertEquals("three", it.next());
        // Remove the element via iterator
        it.remove();
        // The original set must no longer contain the removed element
        assertFalse(set.contains("three"));
        assertEquals(2, set.size());
        // The descending view must also reflect the removal
        assertFalse(descending.contains("three"));
        assertEquals(2, descending.size());
        // Verify the new first element of the descending view
        assertEquals("two", descending.first());
    }

//     @SuppressWarnings("unchecked")
//     private Math.Math.E mapFromSentinel(Object o) {
//         return o == NULL_SENTINEL ? null : ((Math.Math.E) (o));
//     }

//     @Override
//     public Comparator<? extends Math.Math.E> comparator() {
//         // For a descending view we must return the reversed comparator (or null for natural order)
//         return descendingView ? reversedComparator : originalComparator;
//     }

//     @Override
//     public NavigableSet<Math.Math.E> descendingSet() {
//         // The internal descending view already reverses the order.
//         NavigableSet<Object> descInternal = internalSet.descendingSet();
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, descInternal, true);
//     }

//     @Override
//     public Math.Math.E lower(Math.Math.E e) {
//         Object mapped = mapToSentinel(e);
//         return mapFromSentinel(internalSet.lower(mapped));
//     }

//     @Override
//     public Math.Math.E floor(Math.Math.E e) {
//         Object mapped = mapToSentinel(e);
//         return mapFromSentinel(internalSet.floor(mapped));
//     }

//     @Override
//     public Math.Math.E ceiling(Math.Math.E e) {
//         Object mapped = mapToSentinel(e);
//         return mapFromSentinel(internalSet.ceiling(mapped));
//     }

//     @Override
//     public Math.Math.E higher(Math.Math.E e) {
//         Object mapped = mapToSentinel(e);
//         return mapFromSentinel(internalSet.higher(mapped));
//     }

//     @Override
//     public Math.Math.E pollFirst() {
//         return mapFromSentinel(internalSet.pollFirst());
//     }

//     @Override
//     public Math.Math.E pollLast() {
//         return mapFromSentinel(internalSet.pollLast());
//     }

//     @Override
//     public Math.Math.E first() {
//         return mapFromSentinel(internalSet.first());
//     }

//     @Override
//     public Math.Math.E last() {
//         return mapFromSentinel(internalSet.last());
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
//     public boolean contains(Object o) {
//         return internalSet.contains(mapToSentinel(o));
//     }

//     @Override
//     public boolean add(Math.Math.E e) {
//         return internalSet.add(mapToSentinel(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         return internalSet.remove(mapToSentinel(o));
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//     }

//     @Override
//     public Iterator<Math.Math.E> iterator() {
//         final Iterator<Object> it = internalSet.iterator();
//         return new Iterator<Math.Math.E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public java.lang.Math.E next() {
//                 return mapFromSentinel(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public com.cedarsoftware.util.Spliterator<Math.Math.E> spliterator() {
//         return new Spliterator<Math.Math.E>() {
// 
//             private final com.cedarsoftware.util.Spliterator<Object> s = internalSet.spliterator();
// 
//             @Override
//             public boolean tryAdvance(Consumer<? extends java.lang.Math.E> action) {
//                 return s.tryAdvance(o -> action.accept(mapFromSentinel(o)));
//             }
// 
//             @Override
//             public com.cedarsoftware.util.Spliterator<java.lang.Math.E> trySplit() {
//                 Spliterator<Object> split = s.trySplit();
//                 return split == null ? null : new SpliteratorAdapter<>(split);
//             }
// 
//             @Override
//             public long estimateSize() {
//                 return s.estimateSize();
//             }
// 
//             @Override
//             public int characteristics() {
//                 return s.characteristics();
//             }
// 
//             class SpliteratorAdapter<T> implements Spliterator<java.lang.Math.E> {
// 
//                 private final com.cedarsoftware.util.Spliterator<T> delegate;
// 
//                 SpliteratorAdapter(Spliterator<T> delegate) {
//                     this.delegate = delegate;
//                 }
// 
//                 @Override
//                 public boolean tryAdvance(Consumer<? extends java.lang.Math.E> action) {
//                     return delegate.tryAdvance(o -> action.accept(mapFromSentinel(o)));
//                 }
// 
//                 @Override
//                 public com.cedarsoftware.util.Spliterator<java.lang.Math.E> trySplit() {
//                     Spliterator<T> split = delegate.trySplit();
//                     return split == null ? null : new SpliteratorAdapter<>(split);
//                 }
// 
//                 @Override
//                 public long estimateSize() {
//                     return delegate.estimateSize();
//                 }
// 
//                 @Override
//                 public int characteristics() {
//                     return delegate.characteristics();
//                 }
//             }
//         };
//     }

//     @Override
//     public NavigableSet<Math.Math.E> subSet(Math.Math.E fromElement, boolean fromInclusive, Math.Math.E toElement, boolean toInclusive) {
//         Object from = mapToSentinel(fromElement);
//         Object to = mapToSentinel(toElement);
//         NavigableSet<Object> sub = internalSet.subSet(from, fromInclusive, to, toInclusive);
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, sub, descendingView);
//     }

//     @Override
//     public NavigableSet<Math.Math.E> headSet(Math.Math.E toElement, boolean inclusive) {
//         Object to = mapToSentinel(toElement);
//         NavigableSet<Object> head = internalSet.headSet(to, inclusive);
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, head, descendingView);
//     }

//     @Override
//     public NavigableSet<Math.Math.E> tailSet(Math.Math.E fromElement, boolean inclusive) {
//         Object from = mapToSentinel(fromElement);
//         NavigableSet<Object> tail = internalSet.tailSet(from, inclusive);
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, tail, descendingView);
//     }

//     @Override
//     public SortedSet<Math.Math.E> subSet(Math.Math.E fromElement, Math.Math.E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<Math.Math.E> headSet(Math.Math.E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<Math.Math.E> tailSet(Math.Math.E fromElement) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] arr = internalSet.toArray();
//         for (int i = 0; i < arr.length; i++) {
//             arr[i] = mapFromSentinel(arr[i]);
//         }
//         return arr;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         Object[] raw = internalSet.toArray();
//         int size = raw.length;
//         if (a.length < size) {
//             a = ((T[]) (Array.newInstance(a.getClass().getComponentType(), size)));
//         }
//         for (int i = 0; i < size; i++) {
//             a[i] = ((T) (mapFromSentinel(raw[i])));
//         }
//         if (a.length > size) {
//             a[size] = null;
//         }
//         return a;
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends Math.Math.E> c) {
//         boolean modified = false;
//         for (Math.Math.E e : c) {
//             if (add(e)) {
//                 modified = true;
//             }
//         }
//         return modified;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Iterator<Math.Math.E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object o : c) {
            if (remove(o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public String toString() {
        Iterator<Math.Math.E> it = iterator();
        if (!it.hasNext())
            return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (; ; ) {
            Math.Math.E e = it.next();
            sb.append(e == this ? "(this Collection)" : e);
            if (!it.hasNext())
                return sb.append(']').toString();
            sb.append(',').append(' ');
        }
    }
}