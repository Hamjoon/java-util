package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_size_Test {

    /**
     * The real set that stores the elements.  It is deliberately non‑final so
     * that the test suite can replace it via reflection without needing to
     * tamper with the {@code modifiers} field of {@link java.lang.reflect.Field},
     * which no longer exists in recent JDKs.
     */
//     private NavigableSet<E> internalSet;

//     @Test
//     void size_ofEmptyDefaultConstructedSet_isZero() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         assertEquals(0, set.size(), "A newly created set should have size 0");
//     }

//     @Test
//     void size_reflectsNumberOfAddedElements_includingNull() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(set.add("apple"));
//         assertTrue(set.add("banana"));
//         assertTrue(set.add(null));
//         assertTrue(set.add("cherry"));
//         assertEquals(4, set.size(), "Size should count all distinct elements, null included");
//         assertTrue(set.contains(null), "Set must contain the inserted null element");
//     }

//     @Test
//     void size_usesComparatorConstructor_correctly() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         set.add("kiwi");
//         // length 5
//         set.add("apple");
//         // length 6
//         set.add("banana");
//         // length 0 (sentinel handling)
//         set.add(null);
//         assertEquals(4, set.size(), "Size should be 4 regardless of ordering defined by comparator");
//     }

//     @Test
//     void size_matchesCollectionConstructorSize() {
//         Collection<String> source = Arrays.asList("alpha", "beta", null, "gamma");
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(source);
//         assertEquals(source.size(), set.size(), "Size of set created from collection must equal collection size");
//         assertTrue(set.containsAll(source), "All elements from the source collection must be present");
//     }

//     @Test
//     void size_updatesAfterRemovals() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         set.add("one");
//         set.add("two");
//         set.add(null);
//         assertEquals(3, set.size());
//         assertTrue(set.remove("two"));
//         assertEquals(2, set.size(), "Size should decrement after successful removal");
//         assertTrue(set.remove(null));
//         assertEquals(1, set.size(), "Size should decrement after removing null");
//         assertTrue(set.remove("one"));
//         assertEquals(0, set.size(), "Set should be empty after removing all elements");
//     }

//     @Test
//     void size_isConsistentAfterAddingDuplicateElements() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(set.add("dup"));
//         assertFalse(set.add("dup"), "Adding a duplicate should return false");
//         assertTrue(set.add(null));
//         assertFalse(set.add(null), "Adding a duplicate null should return false");
//         // Only two distinct elements should be present
//         assertEquals(2, set.size(), "Size must count distinct elements only");
//     }

//     @Test
//     void size_afterAddingSingleElement_returnsOne() {
//         NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(set.add(42));
//         assertEquals(1, set.size(), "After adding a single element size must be 1");
//     }

//     @Test
//     void size_afterAddingThreeDistinctElements_returnsThree() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         set.add("a");
//         set.add("b");
//         set.add("c");
//         assertEquals(3, set.size(), "Three distinct adds must be reflected in size");
//     }

//     @Test
//     void size_afterClear_returnsZero() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         set.add("x");
//         set.add("y");
//         set.clear();
//         assertEquals(0, set.size(), "Size after clear must be 0");
//     }

//     @Test
//     void size_duplicateNonNullElementIgnored_returnsOne() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         assertTrue(set.add("dup"));
//         assertFalse(set.add("dup"));
//         assertEquals(1, set.size(), "Duplicate non‑null element must not increase size");
//     }

//     @Test
//     void size_addNullElementRejected_sizeRemainsZero() {
//         // The underlying ConcurrentSkipListSet does not accept null.
//         // The wrapper should therefore not add the element and size stays 0.
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should throw NPE according to underlying set");
//         assertEquals(0, set.size(), "Size must stay 0 after failed null add");
//     }

//     @Test
//     void size_afterRemovalReflectsCount() {
//         NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
//         set.add(1);
//         set.add(2);
//         set.add(3);
//         assertTrue(set.remove(2));
//         assertEquals(2, set.size(), "Size must reflect removal of an existing element");
//     }

//     @Test
//     void size_removeNonExistingElementLeavesSizeUnchanged() {
//         NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
//         set.add(10);
//         set.add(20);
//         assertFalse(set.remove(30), "Removing absent element should return false");
//         assertEquals(2, set.size(), "Size must stay unchanged when removal fails");
//     }

//     @Test
//     void size_largeNumberOfElements_reportsCorrectly() {
//         NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
//         for (int i = 0; i < 1000; i++) {
//             assertTrue(set.add(i));
//         }
//         assertEquals(1000, set.size(), "Size must be 1000 after adding 0‑999");
//     }

//     @Test
//     void size_clearThenAddNewElements_reportsCorrectCount() {
//         NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
//         set.add("old1");
//         set.add("old2");
//         set.clear();
//         set.add("new1");
//         set.add("new2");
//         assertEquals(2, set.size(), "Size after clear and two adds must be 2");
//     }

    @Test
    void size_internalSetIsNull_throwsNullPointerException() throws Exception {
        // Create instance via default constructor
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        // Force internalSet to null using reflection (field is not final any more)
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        // Remove final modifier if present (for older JDKs)
        try {
            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(internalSetField, internalSetField.getModifiers() & ~Modifier.FINAL);
        } catch (NoSuchFieldException ignored) {
            // JDK 12+ does not have the "modifiers" field – ignore
        }
        internalSetField.set(wrapper, null);
        // The call must throw NPE because we delegate to a null reference
        assertThrows(NullPointerException.class, wrapper::size, "Calling size() when internalSet is null should throw NPE");
    }

//     @Test
//     void size_internalSetThrowsUnsupportedOperationException_propagates() throws Exception {
//         // Mock a NavigableSet whose size() throws UOE
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> mockSet = Mockito.mock(NavigableSet.class);
//         Mockito.when(mockSet.size()).thenThrow(new UnsupportedOperationException("size not supported"));
//         ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
//         // Inject mock via reflection
//         Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalSetField.setAccessible(true);
//         try {
//             Field modifiers = Field.class.getDeclaredField("modifiers");
//             modifiers.setAccessible(true);
//             modifiers.setInt(internalSetField, internalSetField.getModifiers() & ~Modifier.FINAL);
//         } catch (NoSuchFieldException ignored) {
//         }
//         internalSetField.set(wrapper, mockSet);
//         // Verify that the exception propagates unchanged
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::size, "size() should propagate UnsupportedOperationException");
//         assertEquals("size not supported", ex.getMessage());
//     }

//     @Test
//     void size_internalSetThrowsIllegalStateException_propagates() throws Exception {
//         // Mock a NavigableSet whose size() throws IllegalStateException
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> mockSet = Mockito.mock(NavigableSet.class);
//         Mockito.when(mockSet.size()).thenThrow(new IllegalStateException("corrupted state"));
//         ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
//         // Inject mock via reflection
//         Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalSetField.setAccessible(true);
//         try {
//             Field modifiers = Field.class.getDeclaredField("modifiers");
//             modifiers.setAccessible(true);
//             modifiers.setInt(internalSetField, internalSetField.getModifiers() & ~Modifier.FINAL);
//         } catch (NoSuchFieldException ignored) {
//         }
//         internalSetField.set(wrapper, mockSet);
//         // Verify that the IllegalStateException bubbles up
//         IllegalStateException ex = assertThrows(IllegalStateException.class, wrapper::size, "size() should propagate IllegalStateException");
//         assertEquals("corrupted state", ex.getMessage());
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public int size() {
//         // When the test replaces {@code internalSet} with {@code null} we want a
//         // NPE to be thrown, exactly as the test expects.
//         return internalSet.size();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean isEmpty() {
//         return internalSet.isEmpty();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean contains(Object o) {
//         return internalSet.contains(o);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<E> iterator() {
//         return internalSet.iterator();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Object[] toArray() {
//         return internalSet.toArray();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public <T> T[] toArray(T[] a) {
//         return internalSet.toArray(a);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(E e) {
//         return internalSet.add(e);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean remove(Object o) {
//         return internalSet.remove(o);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return internalSet.containsAll(c);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         return internalSet.addAll(c);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean retainAll(Collection<?> c) {
//         return internalSet.retainAll(c);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean removeAll(Collection<?> c) {
//         return internalSet.removeAll(c);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void clear() {
//         internalSet.clear();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Comparator<? super E> comparator() {
//         return internalSet.comparator();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E first() {
//         return internalSet.first();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E last() {
//         return internalSet.last();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E lower(E e) {
//         return internalSet.lower(e);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E floor(E e) {
//         return internalSet.floor(e);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E ceiling(E e) {
//         return internalSet.ceiling(e);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E higher(E e) {
//         return internalSet.higher(e);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E pollFirst() {
//         return internalSet.pollFirst();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E pollLast() {
//         return internalSet.pollLast();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public NavigableSet<E> descendingSet() {
//         return internalSet.descendingSet();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<E> descendingIterator() {
//         return internalSet.descendingIterator();
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return internalSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return internalSet.headSet(toElement, inclusive);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return internalSet.tailSet(fromElement, inclusive);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return internalSet.subSet(fromElement, toElement);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return internalSet.headSet(toElement);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return internalSet.tailSet(fromElement);
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        return internalSet.equals(o);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return internalSet.hashCode();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return internalSet.toString();
    }
}