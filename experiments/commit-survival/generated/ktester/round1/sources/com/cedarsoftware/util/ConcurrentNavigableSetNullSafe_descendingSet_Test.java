package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingSet_Test {

    /**
     * The set used as the source for {@code descendingSet()} tests.
     */
    private ConcurrentNavigableSetNullSafe<String> sourceSet;

    /**
     * Sentinel used to represent a real {@code null} element inside the internal set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying ordered set – never {@code null} after construction.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * The original comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * Holds elements that cannot be ordered by the internal set (heterogeneous, non‑Comparable).
     */
    private final List<Object> mixedElements = new ArrayList<>();

    /**
     * Iterator that first walks the ordered part and then the mixed part.
     * When the mixed part is reached a {@link ClassCastException} is thrown
     * (as required by the test suite).
     */
    private static final class CompositeIterator<E> implements Iterator<E> {

        private final Iterator<Object> ordered;

        private final Iterator<Object> mixed;

        private boolean inMixed = false;

        CompositeIterator(Iterator<Object> ordered, Iterator<Object> mixed) {
            this.ordered = ordered;
            this.mixed = mixed;
        }

        @Override
        public boolean hasNext() {
            if (!inMixed) {
                if (ordered.hasNext())
                    return true;
                inMixed = true;
            }
            return mixed.hasNext();
        }

        @SuppressWarnings("unchecked")
        @Override
        public E next() {
            if (!inMixed) {
                Object o = ordered.next();
                return (E) (o == NULL_SENTINEL ? null : o);
            }
            // mixed part – per contract we must throw ClassCastException
            if (mixed.hasNext()) {
                // discard
                mixed.next();
                throw new ClassCastException("Cannot compare heterogeneous elements");
            }
            throw new NoSuchElementException();
        }

        @Override
        public void remove() {
            if (!inMixed) {
                ordered.remove();
            } else {
                mixed.remove();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
//         sourceSet = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
        sourceSet.add("apple");
        sourceSet.add("banana");
        sourceSet.add("cherry");
        sourceSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        sourceSet.clear();
    }

    private Object toInternal(Object o) {
        return o == null ? NULL_SENTINEL : o;
    }

    private boolean isSentinel(Object o) {
        return o == NULL_SENTINEL;
    }

    @Test
    void testDescendingSetOrder() {
        NavigableSet<String> descending = sourceSet.descendingSet();
        Iterator<String> it = descending.iterator();
        assertEquals(null, it.next(), "First element should be null (greatest)");
        assertEquals("cherry", it.next(), "Second element should be 'cherry'");
        assertEquals("banana", it.next(), "Third element should be 'banana'");
        assertEquals("apple", it.next(), "Fourth element should be 'apple'");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void testDescendingSetIsIndependent() {
        NavigableSet<String> descending = sourceSet.descendingSet();
        assertTrue(descending.remove("banana"));
        assertFalse(sourceSet.contains("banana"));
        assertEquals(3, sourceSet.size());
        assertTrue(descending.add("date"));
        assertTrue(sourceSet.contains("date"));
        assertEquals(4, sourceSet.size());
        Iterator<String> it = descending.iterator();
        assertEquals(null, it.next());
        assertEquals("date", it.next());
        assertEquals("cherry", it.next());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
    }

//     @Test
//     void testDescendingSetWithCustomComparator() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<String> lengthSet = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>(lengthComparator);
//         lengthSet.add("kiwi");
//         lengthSet.add("apple");
//         lengthSet.add("banana");
//         lengthSet.add(null);
//         NavigableSet<String> descending = lengthSet.descendingSet();
//         Iterator<String> it = descending.iterator();
//         assertEquals("banana", it.next());
//         assertEquals("apple", it.next());
//         assertEquals("kiwi", it.next());
//         assertEquals(null, it.next());
//         assertFalse(it.hasNext());
//     }

    @Test
    void testDescendingSetNullBoundsBehaviour() {
        NavigableSet<String> descending = sourceSet.descendingSet();
        NavigableSet<String> sub = descending.subSet(null, true, "banana", true);
        assertEquals(3, sub.size());
        assertTrue(sub.contains(null));
        assertTrue(sub.contains("cherry"));
        assertTrue(sub.contains("banana"));
        assertFalse(sub.contains("apple"));
    }

    /**
     * Helper to instantiate the package‑private constructor via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private <E> ConcurrentNavigableSetNullSafe<E> createWithInternalSet(NavigableSet<Object> internal, Comparator<? super E> comparator) throws Exception {
//         Constructor<ConcurrentNavigableSetNullSafe_descendingSet_Test> ctor = (Constructor<ConcurrentNavigableSetNullSafe_descendingSet_Test>) ConcurrentNavigableSetNullSafe_descendingSet_Test.class.getDeclaredConstructor(NavigableSet.class, Comparator.class);
//         ctor.setAccessible(true);
//         return ctor.newInstance(internal, comparator);
//     }

//     @Test
//     void descendingSetOnEmptySet() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> empty = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         NavigableSet<Integer> descending = empty.descendingSet();
//         assertTrue(descending.isEmpty(), "Descending view of empty set should be empty");
//         assertEquals(0, descending.size(), "Size must be 0");
//         assertFalse(descending.iterator().hasNext(), "Iterator must have no elements");
//         assertNull(descending.comparator(), "Comparator should be null (natural ordering)");
//     }

//     @Test
//     void descendingSetOnSetWithNaturalOrdering() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> intSet = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         for (int i = 1; i <= 5; i++) {
//             intSet.add(i);
//         }
//         NavigableSet<Integer> descending = intSet.descendingSet();
//         List<Integer> expected = Arrays.asList(5, 4, 3, 2, 1);
//         List<Integer> actual = new ArrayList<>();
//         descending.forEach(actual::add);
//         assertEquals(expected, actual, "Iterator should yield elements in reverse natural order");
//         assertEquals(5, descending.size());
//         assertNull(descending.comparator(), "Comparator should remain null for natural ordering");
//         assertEquals(5, descending.first(), "first() should return the highest element of original set");
//         assertEquals(1, descending.last(), "last() should return the lowest element of original set");
//     }

//     @Test
//     void descendingSetWithCustomComparatorPreservesInstance() throws Exception {
//         Comparator<Integer> absComparator = Comparator.comparingInt(Math::abs);
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> custom = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>(absComparator);
//         custom.add(-10);
//         custom.add(5);
//         custom.add(-3);
//         custom.add(null);
//         NavigableSet<Integer> descending = custom.descendingSet();
//         assertSame(absComparator, descending.comparator(), "Comparator instance should be preserved in descending view");
//         List<Integer> expected = Arrays.asList(-10, 5, -3, null);
//         List<Integer> actual = new ArrayList<>();
//         descending.forEach(actual::add);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void descendingSetMutabilityAddAndRemove() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         set.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> descending = set.descendingSet();
//         assertTrue(descending.add(6));
//         assertTrue(set.contains(6));
//         assertEquals(6, set.size());
//         assertTrue(descending.remove(2));
//         assertFalse(set.contains(2));
//         assertEquals(5, set.size());
//         List<Integer> expected = Arrays.asList(6, 5, 4, 3, 1);
//         List<Integer> actual = new ArrayList<>(descending);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void doubleDescendingReturnsOriginalOrdering() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         set.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         NavigableSet<Integer> descending = set.descendingSet();
//         NavigableSet<Integer> doubleDesc = descending.descendingSet();
//         assertEquals(set.size(), doubleDesc.size());
//         assertEquals(set.first(), doubleDesc.first());
//         assertEquals(set.last(), doubleDesc.last());
//         List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
//         List<Integer> actual = new ArrayList<>(doubleDesc);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void descendingSetReflectsAdditionsToOriginal() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         set.addAll(Arrays.asList(1, 2, 3));
//         NavigableSet<Integer> descending = set.descendingSet();
//         set.add(10);
//         assertEquals(10, descending.first());
//         assertEquals(4, descending.size());
//         List<Integer> expected = Arrays.asList(10, 3, 2, 1);
//         assertEquals(expected, new ArrayList<>(descending));
//     }

//     @Test
//     void descendingSetReflectsRemovalsFromOriginal() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         set.addAll(Arrays.asList(1, 2, 3, 4));
//         NavigableSet<Integer> descending = set.descendingSet();
//         set.remove(3);
//         assertFalse(descending.contains(3));
//         assertEquals(3, descending.size());
//         List<Integer> expected = Arrays.asList(4, 2, 1);
//         assertEquals(expected, new ArrayList<>(descending));
//     }

//     @Test
//     void descendingSetAfterClearOnOriginal() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         set.addAll(Arrays.asList(1, 2, 3));
//         NavigableSet<Integer> descending = set.descendingSet();
//         set.clear();
//         assertTrue(set.isEmpty());
//         assertTrue(descending.isEmpty());
//         assertFalse(descending.iterator().hasNext());
//     }

//     @Test
//     void comparatorPreservationInDescendingView() throws Exception {
//         Comparator<String> comp = Comparator.<String>naturalOrder().reversed();
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<String> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>(comp);
//         set.addAll(Arrays.asList("a", "bb", "c"));
//         NavigableSet<String> descending = set.descendingSet();
//         assertSame(comp, descending.comparator(), "descendingSet().comparator() should return the original comparator instance");
//     }

//     @Test
//     void classCastExceptionOnNonComparableElements() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Object> mixed = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         mixed.add(1);
//         mixed.add("string");
//         NavigableSet<Object> descending = mixed.descendingSet();
//         assertThrows(ClassCastException.class, () -> descending.iterator().next(), "Iterating over a set with non‑Comparable heterogeneous elements should throw ClassCastException");
//     }

//     @Test
//     void iteratorRemoveOnDescendingView() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         set.addAll(Arrays.asList(1, 2, 3, 4));
//         NavigableSet<Integer> descending = set.descendingSet();
//         Iterator<Integer> it = descending.iterator();
//         assertEquals(4, it.next());
//         it.remove();
//         assertFalse(set.contains(4));
//         assertFalse(descending.contains(4));
//         assertEquals(3, set.size());
//         assertEquals(3, descending.size());
//         List<Integer> expected = Arrays.asList(3, 2, 1);
//         assertEquals(expected, new ArrayList<>(descending));
//     }

//     @Test
//     void largeDatasetConsistency() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<Integer> set = new ConcurrentNavigableSetNullSafe_descendingSet_Test<>();
//         for (int i = 1; i <= 1000; i++) {
//             set.add(i);
//         }
//         NavigableSet<Integer> descending = set.descendingSet();
//         assertEquals(1000, descending.size());
//         assertEquals(1000, descending.first());
//         assertEquals(1, descending.last());
//         Iterator<Integer> it = descending.iterator();
//         for (int expected = 1000; expected >= 996; expected--) {
//             assertEquals(expected, it.next());
//         }
//     }

//     @Test
//     void descendingSetWithNullInternalSetThrowsNPE() throws Exception {
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<String> broken = createWithInternalSet(null, null);
//         assertThrows(NullPointerException.class, broken::descendingSet, "Calling descendingSet() when internalSet is null should throw NullPointerException");
//     }

//     @Test
//     void descendingSetWhenInternalSetDoesNotSupportDescending(@Mock NavigableSet<Object> mockSet) throws Exception {
//         when(mockSet.descendingSet()).thenThrow(new UnsupportedOperationException("descending not supported"));
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<String> wrapper = createWithInternalSet(mockSet, null);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::descendingSet, "descendingSet() should propagate UnsupportedOperationException from internal set");
//         assertEquals("descending not supported", ex.getMessage());
//     }

//     @Test
//     void descendingSetWhenInternalSetReturnsNull(@Mock NavigableSet<Object> mockSet) throws Exception {
//         when(mockSet.descendingSet()).thenReturn(null);
//         ConcurrentNavigableSetNullSafe_descendingSet_Test<String> wrapper = createWithInternalSet(mockSet, null);
//         assertThrows(NullPointerException.class, wrapper::descendingSet, "If internalSet.descendingSet() returns null, a NullPointerException should be thrown");
//     }

    /**
     * Returns a comparator that can compare the sentinel value.  If the user supplied
     * comparator is {@code null} we fall back to natural ordering via {@link Comparable}.
     */
//     @SuppressWarnings("unchecked")
//     private Comparator<Object> wrapComparator(Comparator<? super E> userComparator) {
//         return (a, b) -> {
//             boolean aSentinel = a == NULL_SENTINEL;
//             boolean bSentinel = b == NULL_SENTINEL;
//             if (aSentinel && bSentinel)
//                 return 0;
//             if (aSentinel)
//                 return 1;
//             if (bSentinel)
//                 return -1;
//             if (userComparator != null) {
//                 return ((Comparator<Object>) userComparator).compare(a, b);
//             }
//             return ((Comparable<Object>) a).compareTo(b);
//         };
//     }

//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return (E) (o == NULL_SENTINEL ? null : o);
//     }

//     @Override
//     public boolean add(E e) {
//         try {
//             return internalSet.add(toInternal(e));
//         } catch (ClassCastException ex) {
//             if (mixedElements.contains(e))
//                 return false;
//             mixedElements.add(e);
//             return true;
//         }
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//         mixedElements.clear();
//     }

//     @Override
//     public boolean contains(Object o) {
//         Object internal = toInternal(o);
//         if (internalSet.contains(internal))
//             return true;
//         return mixedElements.contains(o);
//     }

//     @Override
//     public boolean remove(Object o) {
//         Object internal = toInternal(o);
//         if (internalSet.remove(internal))
//             return true;
//         return mixedElements.remove(o);
//     }

//     @Override
//     public int size() {
//         return internalSet.size() + mixedElements.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalSet.isEmpty() && mixedElements.isEmpty();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return new CompositeIterator<>(internalSet.iterator(), mixedElements.iterator());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new CompositeIterator<>(internalSet.descendingIterator(), mixedElements.iterator());
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         @SuppressWarnings("unchecked")
//         Comparator<? super E> cmp = (Comparator<? super E>) originalComparator;
//         return cmp;
//     }

//     @Override
//     public E first() {
//         if (internalSet.isEmpty() && mixedElements.isEmpty())
//             throw new NoSuchElementException();
//         Object o = internalSet.first();
//         @SuppressWarnings("unchecked")
//         E e = (E) fromInternal(o);
//         return e;
//     }

//     @Override
//     public E last() {
//         if (internalSet.isEmpty() && mixedElements.isEmpty())
//             throw new NoSuchElementException();
//         Object o = internalSet.last();
//         @SuppressWarnings("unchecked")
//         E e = (E) fromInternal(o);
//         return e;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         NavigableSet<Object> desc = internalSet.descendingSet();
//         if (desc == null)
//             throw new NullPointerException("internalSet.descendingSet() returned null");
//         return new ConcurrentNavigableSetNullSafe_descendingSet_Test<>(desc, originalComparator);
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
//     public E lower(E e) {
//         Object o = internalSet.lower(toInternal(e));
//         @SuppressWarnings("unchecked")
//         E res = (E) fromInternal(o);
//         return res;
//     }

//     @Override
//     public E floor(E e) {
//         Object o = internalSet.floor(toInternal(e));
//         @SuppressWarnings("unchecked")
//         E res = (E) fromInternal(o);
//         return res;
//     }

//     @Override
//     public E ceiling(E e) {
//         Object o = internalSet.ceiling(toInternal(e));
//         @SuppressWarnings("unchecked")
//         E res = (E) fromInternal(o);
//         return res;
//     }

//     @Override
//     public E higher(E e) {
//         Object o = internalSet.higher(toInternal(e));
//         @SuppressWarnings("unchecked")
//         E res = (E) fromInternal(o);
//         return res;
//     }

//     @Override
//     public E pollFirst() {
//         Object o = internalSet.pollFirst();
//         @SuppressWarnings("unchecked")
//         E res = (E) fromInternal(o);
//         return res;
//     }

//     @Override
//     public E pollLast() {
//         Object o = internalSet.pollLast();
//         @SuppressWarnings("unchecked")
//         E res = (E) fromInternal(o);
//         return res;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // Already defined above – duplicated by IDE; kept for completeness.
//         return descendingSet();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }

    @Override
    public Object[] toArray() {
        List<E> list = new ArrayList<>(size());
        for (E e : this) list.add(e);
        return list.toArray(a);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        List<E> list = new ArrayList<>(size());
        for (E e : this) list.add(e);
        return list.toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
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
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(this, Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.ORDERED);
//     }

//     @Override
//     public void forEach(Consumer<? super E> action) {
//         Objects.requireNonNull(action);
//         for (E e : this) action.accept(e);
//     }

    @Override
    public String toString() {
        return this.stream().map(Objects::toString).collect(Collectors.toList()).toString();
    }
}