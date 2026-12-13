package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.NavigableSet;
import java.util.Iterator;
import java.util.Arrays;
import java.util.Comparator;
import java.util.SortedSet;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingIterator_Test {

    /**
     * Set used by all tests in this class.
     */
    private NavigableSet<String> set;

    /**
     * sentinel used to represent a real {@code null} value inside the internal set
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * the real concurrent set that stores either the element or the sentinel
     */
    private final NavigableSet<Object> internalSet;

    /**
     * comparator supplied by the user – works on the real element type (may be {@code null})
     */
//     private final Comparator<? super E> userComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (natural ordering) for simplicity.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a known order that includes a null element.
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // Verify the set contains exactly the four elements.
        assertEquals(4, set.size());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to guarantee isolation between tests.
        set.clear();
    }

    /**
     * converts a possibly {@code null} element to the internal representation
     */
//     private Object mask(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

    @Test
    void testDescendingIteratorOrder() {
        Iterator<String> it = set.descendingIterator();
        // Expected order is reverse of natural ordering: null (sentinel), cherry, banana, apple
        assertTrue(it.hasNext());
        assertNull(it.next(), "First element of descending iterator should be the null sentinel");
        assertTrue(it.hasNext());
        assertEquals("cherry", it.next(), "Second element should be 'cherry'");
        assertTrue(it.hasNext());
        assertEquals("banana", it.next(), "Third element should be 'banana'");
        assertTrue(it.hasNext());
        assertEquals("apple", it.next(), "Fourth element should be 'apple'");
        assertFalse(it.hasNext(), "No more elements should be present");
    }

    @Test
    void testDescendingIteratorRemove() {
        Iterator<String> it = set.descendingIterator();
        // Remove the first element (null) via iterator.remove()
        assertTrue(it.hasNext());
        assertNull(it.next());
        // removes the null element from the set
        it.remove();
        // After removal, the set size should decrease.
        assertEquals(3, set.size());
        assertFalse(set.contains(null));
        // Continue iteration to remove "cherry"
        assertTrue(it.hasNext());
        assertEquals("cherry", it.next());
        it.remove();
        assertEquals(2, set.size());
        assertFalse(set.contains("cherry"));
        // Remaining elements should be "banana" and "apple" in that order.
        assertTrue(it.hasNext());
        assertEquals("banana", it.next());
        assertTrue(it.hasNext());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
        // Verify the final content of the set using the regular (ascending) iterator.
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("banana"));
        assertEquals(2, set.size());
    }

    @Test
    void testDescendingIteratorWithCustomComparator() {
        // Use a comparator that orders strings by length (null is treated as length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // Populate with elements of varying length plus null.
        assertTrue(set.add("a"));
        assertTrue(set.add("bb"));
        assertTrue(set.add("ccc"));
        assertTrue(set.add(null));
        // Descending iterator should give longest to shortest (null last)
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals("ccc", it.next());
        assertTrue(it.hasNext());
        assertEquals("bb", it.next());
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Test group: testDescendingIterator_NullInternalSet
     * Verify that a NullPointerException is thrown when internalSet is null.
     */
    @Test
    void testDescendingIterator_NullInternalSet() throws Exception {
        // Create an instance using the public constructor.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private final field 'internalSet' to null.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, null);
        // The call should fail with NPE because we try to invoke internalSet.descendingIterator().
        assertThrows(NullPointerException.class, customSet::descendingIterator, "descendingIterator() should throw NPE when internalSet is null");
    }

    /**
     * Test group: testDescendingIterator_IncompatibleElement
     * Underlying set holds Integer objects while the wrapper is typed as String.
     * The next() call should cause a ClassCastException.
     */
    @Test
    void testDescendingIterator_IncompatibleElement() throws Exception {
        // Create a wrapper typed as String.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        // Prepare a ConcurrentSkipListSet<Integer> with some integers.
        ConcurrentSkipListSet<Integer> intSet = new ConcurrentSkipListSet<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        // Inject the integer set into the wrapper via reflection.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, intSet);
        // Obtain the descending iterator and trigger next().
        Iterator<String> it = customSet.descendingIterator();
        // The first call to next() attempts to cast Integer to String => ClassCastException.
        assertThrows(ClassCastException.class, it::next, "Calling next() should throw ClassCastException when element types are incompatible");
    }

    /**
     * Test group: testDescendingIterator_RemoveWithoutNext
     * Calling remove() before any next() should forward to the underlying iterator
     * and throw IllegalStateException as per the Iterator contract.
     */
    @Test
    void testDescendingIterator_RemoveWithoutNext() throws Exception {
        // Create a wrapper and inject a simple set containing two strings.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList("a", "b"));
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, backing);
        Iterator<String> it = customSet.descendingIterator();
        // According to Iterator contract, remove() before next() must throw IllegalStateException.
        assertThrows(IllegalStateException.class, it::remove, "remove() without a preceding next() should throw IllegalStateException");
    }

    /**
     * Test group: testDescendingIterator_NextBeyondEnd
     * After iterating past the last element, a subsequent next() call should throw NoSuchElementException.
     */
    @Test
    void testDescendingIterator_NextBeyondEnd() throws Exception {
        // Create a wrapper and inject a set with a single element.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("x");
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, backing);
        Iterator<String> it = customSet.descendingIterator();
        // First call returns the only element.
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        // No more elements – next() now must throw NoSuchElementException.
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after the iterator is exhausted should throw NoSuchElementException");
    }

    /**
     * converts the internal representation back to the external element type
     */
//     @SuppressWarnings("unchecked")
//     private E unmask(Object o) {
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public E first() {
//         return unmask(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmask(internalSet.last());
//     }

//     @Override
//     public E lower(E e) {
//         return unmask(internalSet.lower(mask(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return unmask(internalSet.floor(mask(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         return unmask(internalSet.ceiling(mask(e)));
//     }

//     @Override
//     public E higher(E e) {
//         return unmask(internalSet.higher(mask(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return unmask(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmask(internalSet.pollLast());
//     }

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
//                 return unmask(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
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
//                 return unmask(it.next());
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
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.descendingSet(), userComparator);
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.subSet(mask(fromElement), fromInclusive, mask(toElement), toInclusive), userComparator);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.headSet(mask(toElement), inclusive), userComparator);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.tailSet(mask(fromElement), inclusive), userComparator);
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
//     public boolean add(E e) {
//         return internalSet.add(mask(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         //noinspection unchecked
//         return internalSet.remove(mask((E) o));
//     }

//     @Override
//     public boolean contains(Object o) {
//         //noinspection unchecked
//         return internalSet.contains(mask((E) o));
//     }

//     @Override
//     public int size() {
//         return internalSet.size();
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalSet.isEmpty();
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] raw = internalSet.toArray();
//         for (int i = 0; i < raw.length; i++) {
//             raw[i] = unmask(raw[i]);
//         }
//         return raw;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         Object[] raw = internalSet.toArray();
//         int size = raw.length;
//         T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         for (int i = 0; i < size; i++) {
//             result[i] = (T) unmask(raw[i]);
//         }
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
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
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             if (!c.contains(it.next())) {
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
//         for (Object o : c) {
//             changed |= remove(o);
//         }
//         return changed;
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(this, Spliterator.SORTED | Spliterator.DISTINCT);
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> that = (Set<?>) o;
//         return this.size() == that.size() && this.containsAll(that);
//     }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null ? 0 : e.hashCode());
//         }
//         return h;
//     }
}