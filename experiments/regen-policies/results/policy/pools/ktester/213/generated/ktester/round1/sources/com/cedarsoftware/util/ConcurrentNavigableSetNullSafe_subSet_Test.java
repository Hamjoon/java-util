package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Consumer;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_subSet_Test implements NavigableSet<E> {

    private NavigableSet<String> set;

    /**
     * sentinel used to represent a stored {@code null}
     */
    private static final Object SENTINEL = new Object();

    /**
     * original comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * underlying concurrent set that stores either the real element or the sentinel
     */
    private final NavigableSet<Object> internalSet;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test – the default tests use a small alphabetic set.
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add("d");
        set.add("e");
        // null is allowed and will be masked internally
        set.add(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that lingering state does not affect other tests
        set.clear();
    }

//     private static Stream<Arguments> validNonNullBoundsProvider() {
//         return Stream.of(Arguments.of("Subset from \"b\" (inclusive) to \"d\" (exclusive) should contain only the elements that lie between them.", "b", true, "d", false, Arrays.asList("b", "c")), Arguments.of("Subset from \"b\" (exclusive) to \"d\" (inclusive) should start after \"b\" and include \"d\".", "b", false, "d", true, Arrays.asList("c", "d")), Arguments.of("When the lower and upper bounds are equal and both inclusive, the resulting set must contain that single element.", "c", true, "c", true, Collections.singletonList("c")), Arguments.of("When the lower and upper bounds are equal but both exclusive, the resulting set must be empty.", "c", false, "c", false, Collections.emptyList()));
//     }

//     private static Stream<Arguments> nullBoundsProvider() {
//         return Stream.of(// null lower bound, inclusive upper bound "c"
//         Arguments.of("A null lower bound (treated as the smallest possible value) together with an inclusive upper bound \"c\" should return the full prefix of the set, including the stored null element.", null, true, "c", true, Arrays.asList(null, "a", "b", "c")), // lower bound "c", upper bound null – should throw IllegalArgumentException
//         Arguments.of("A null upper bound is considered greater than any non‑null element; however the underlying ConcurrentSkipListSet throws IllegalArgumentException when the lower bound is greater than the upper bound. The test verifies that the method propagates this exception.", "c", true, null, true, IllegalArgumentException.class), // both bounds null – full set
//         Arguments.of("Both bounds are null, which should map to the sentinel representing null on both sides, resulting in the full set (including the stored null element).", null, true, null, true, Arrays.asList(null, "a", "b", "c", "d", "e")));
//     }

//     private static Stream<Arguments> invalidRangeProvider() {
//         return Stream.of(Arguments.of("When the lower bound is greater than the upper bound, the underlying NavigableSet throws IllegalArgumentException. The test confirms that the wrapper method does not swallow the exception.", "e", true, "a", true), Arguments.of("Even with mixed inclusivity flags, a lower bound that is strictly greater than the upper bound must cause an exception.", "d", false, "c", true));
//     }

//     private static Stream<Arguments> incompatibleTypeProvider() {
//         return Stream.of(Arguments.of("The underlying set holds String elements. Passing an Integer as the lower bound should cause the internal ConcurrentSkipListSet to throw ClassCastException, which must propagate through subSet.", 1, true, "d", false), Arguments.of("The set contains Strings, but the upper bound is a Boolean. The call should fail with ClassCastException from the underlying set.", "b", true, true, true));
//     }

    private static Object toInternal(Object o) {
        return o == null ? SENTINEL : o;
    }

    /**
     * Builds the comparator used by the internal {@link ConcurrentSkipListSet}.
     */
    private static <E> Comparator<Object> createInternalComparator(Comparator<? super E> userComp) {
        return (o1, o2) -> {
            // both are the sentinel → equal
            if (o1 == SENTINEL && o2 == SENTINEL)
                return 0;
            // sentinel is defined as the smallest element
            if (o1 == SENTINEL)
                return -1;
            if (o2 == SENTINEL)
                return 1;
            @SuppressWarnings("unchecked")
            E e1 = (E) o1;
            @SuppressWarnings("unchecked")
            E e2 = (E) o2;
            if (userComp != null)
                return userComp.compare(e1, e2);
            // natural ordering
            return ((Comparable<? super E>) e1).compareTo(e2);
        };
    }

//     @Test
//     void testSubSetInclusiveInclusiveWithNullUpperBound() {
//         // Subset from "banana" (inclusive) to null (inclusive) should contain banana, cherry, null
//         NavigableSet<String> sub = set.subSet("banana", true, null, true);
//         assertEquals(3, sub.size(), "Subset should contain three elements");
//         assertTrue(sub.contains("banana"));
//         assertTrue(sub.contains("cherry"));
//         assertTrue(sub.contains(null));
//     }

//     @Test
//     void testSubSetInclusiveExclusive() {
//         // Subset from "banana" (inclusive) to "cherry" (exclusive) should contain only "banana"
//         NavigableSet<String> sub = set.subSet("banana", true, "cherry", false);
//         assertEquals(1, sub.size(), "Subset should contain only the lower bound element");
//         assertTrue(sub.contains("banana"));
//         assertFalse(sub.contains("cherry"));
//     }

//     @Test
//     void testSubSetExclusiveExclusive() {
//         // Subset from "banana" (exclusive) to null (exclusive) should contain only "cherry"
//         NavigableSet<String> sub = set.subSet("banana", false, null, false);
//         assertEquals(1, sub.size(), "Subset should contain only the element strictly between bounds");
//         assertTrue(sub.contains("cherry"));
//         assertFalse(sub.contains("banana"));
//         assertFalse(sub.contains(null));
//     }

//     @Test
//     void testSubSetModificationReflectsOriginalSet() {
//         // Obtain a mutable subset and add a new element through it
//         NavigableSet<String> sub = set.subSet("banana", true, null, true);
//         assertTrue(sub.add("date"));
//         // The original set should now contain the newly added element
//         assertTrue(set.contains("date"));
//         // Size checks
//         assertEquals(5, set.size(), "Original set should have grown by one element");
//         assertEquals(4, sub.size(), "Subset size should reflect the added element");
//     }

//     @Test
//     void testSubSetEmptyWhenLowerBoundGreaterThanUpperBound() {
//         // From a value that is greater than any existing element to null should be empty
//         NavigableSet<String> sub = set.subSet("zebra", true, null, true);
//         assertTrue(sub.isEmpty(), "Subset should be empty when lower bound is beyond all elements");
//     }

//     @Test
//     void testSubSetIteratesInCorrectOrder() {
//         // Verify that iteration order of the subset respects the original ordering (including null)
//         NavigableSet<String> sub = set.subSet("banana", true, null, true);
//         Iterator<String> it = sub.iterator();
//         assertEquals("banana", it.next());
//         assertEquals("cherry", it.next());
//         assertEquals(null, it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void testSubSetWithCustomComparator() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> customSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         customSet.add("a");
//         customSet.add("bb");
//         customSet.add("ccc");
//         // length 0
//         customSet.add(null);
//         // Subset from "bb" (inclusive) to null (exclusive) – based on length ordering
//         NavigableSet<String> sub = customSet.subSet("bb", true, null, false);
//         // Ordering by length: null(0), "a"(1), "bb"(2), "ccc"(3)
//         // Subset should contain "bb" only because null is exclusive and has smaller length
//         assertEquals(1, sub.size());
//         assertTrue(sub.contains("bb"));
//         assertFalse(sub.contains("ccc"));
//         assertFalse(sub.contains(null));
//     }

    /**
     * Group: Valid subsets with non‑null bounds **
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validNonNullBoundsProvider")
//     void testValidNonNullBounds(String description, String from, boolean fromInc, String to, boolean toInc, List<String> expected) {
//         NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
//         assertEquals(expected.size(), sub.size(), description);
//         assertTrue(sub.containsAll(expected), description);
//     }

    /**
     * Group: Null handling in bounds **
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("nullBoundsProvider")
//     void testNullBounds(String description, String from, boolean fromInc, String to, boolean toInc, Object expected) {
//         if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class)) {
//             // Expected exception case
//             assertThrows((Class<? extends Throwable>) expected, () -> set.subSet(from, fromInc, to, toInc), description);
//         } else {
//             @SuppressWarnings("unchecked")
//             List<String> expectedList = (List<String>) expected;
//             NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
//             assertEquals(expectedList.size(), sub.size(), description);
//             assertTrue(sub.containsAll(expectedList), description);
//         }
//     }

    /**
     * Group: Invalid range handling **
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("invalidRangeProvider")
//     void testInvalidRange(String description, String from, boolean fromInc, String to, boolean toInc) {
//         assertThrows(IllegalArgumentException.class, () -> set.subSet(from, fromInc, to, toInc), description);
//     }

    /**
     * Group: Returned set type and mutability **
     */
//     @Test
//     void testReturnedSetTypeAndMutability() {
//         // Verify that the returned subset is a ConcurrentNavigableSetNullSafe and is mutable.
//         NavigableSet<String> sub = set.subSet("b", true, "d", true);
//         assertTrue(sub instanceof ConcurrentNavigableSetNullSafe, "Returned subset must be an instance of ConcurrentNavigableSetNullSafe");
//         assertEquals(Arrays.asList("b", "c", "d"), new ArrayList<>(sub), "Subset should contain b, c, d in order");
//         // Mutate the subset and ensure the original set reflects the change.
//         assertTrue(sub.add("f"));
//         assertTrue(set.contains("f"));
//         assertTrue(sub.contains("f"));
//     }

    /**
     * Group: Incompatible element type **
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("incompatibleTypeProvider")
//     void testIncompatibleElementType(String description, Object from, boolean fromInc, Object to, boolean toInc) {
//         assertThrows(ClassCastException.class, () -> ((NavigableSet) set).subSet(from, fromInc, to, toInc), description);
//     }

    /**
     * Group: Custom comparator exception propagation **
     */
//     @Test
//     void testCustomComparatorExceptionPropagation() {
//         // Comparator that throws IllegalArgumentException for any comparison.
//         Comparator<String> explodingComparator = (o1, o2) -> {
//             throw new IllegalArgumentException("Comparator deliberately fails");
//         };
//         NavigableSet<String> explodingSet = new ConcurrentNavigableSetNullSafe<>(explodingComparator);
//         explodingSet.add("a");
//         explodingSet.add("b");
//         // null is allowed
//         explodingSet.add(null);
//         // Calling subSet with a null lower bound triggers the comparator and should propagate the exception.
//         assertThrows(IllegalArgumentException.class, () -> explodingSet.subSet(null, true, "b", true), "Comparator exception must be propagated by subSet");
//     }

//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == SENTINEL ? null : (E) o;
//     }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(toInternal(e));
//     }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(toInternal(o));
    }

    @Override
    public boolean contains(Object o) {
        return internalSet.contains(toInternal(o));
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

    @Override
    public Object[] toArray() {
        Object[] arr = internalSet.toArray();
        for (int i = 0; i < arr.length; i++) if (arr[i] == SENTINEL)
            arr[i] = null;
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Object[] src = internalSet.toArray();
        int size = src.length;
        T[] r = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            Object v = src[i];
            r[i] = (T) (v == SENTINEL ? null : v);
        }
        if (r.length > size)
            r[size] = null;
        return r;
    }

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
//     public Comparator<? super E> comparator() {
//         return originalComparator;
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
//     public NavigableSet<E> descendingSet() {
//         NavigableSet<Object> desc = internalSet.descendingSet();
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, desc);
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
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         NavigableSet<Object> view = internalSet.subSet(toInternal(fromElement), fromInclusive, toInternal(toElement), toInclusive);
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, view);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         NavigableSet<Object> view = internalSet.headSet(toInternal(toElement), inclusive);
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, view);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         NavigableSet<Object> view = internalSet.tailSet(toInternal(fromElement), inclusive);
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, view);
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
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean modified = false;
//         for (E e : c) if (add(e))
//             modified = true;
//         return modified;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        Iterator<E> it = iterator();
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
        Objects.requireNonNull(c);
        boolean modified = false;
        for (Object o : c) if (remove(o))
            modified = true;
        return modified;
    }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(this, Spliterator.SORTED | Spliterator.DISTINCT);
//     }

//     @Override
//     public void forEach(Consumer<? super E> action) {
//         Objects.requireNonNull(action);
//         for (E e : this) action.accept(e);
//     }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (E e : this) h += (e == null ? 0 : e.hashCode());
        return h;
    }

    @Override
    public String toString() {
        Iterator<E> it = iterator();
        if (!it.hasNext())
            return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (; ; ) {
            E e = it.next();
            sb.append(e == this ? "(this Set)" : e);
            if (!it.hasNext())
                return sb.append(']').toString();
            sb.append(',').append(' ');
        }
    }
}