package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_contains_Test implements NavigableSet<E> {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The underlying mutable navigable set.
     */
//     private NavigableSet<E> navSet;

//     @BeforeEach
    void setupBeforeEach() {
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

//     private static Stream<Arguments> basicDelegationProvider() {
//         return Stream.of(Arguments.of("apple", "true"), Arguments.of("banana", "false"), Arguments.of(null, "java.lang.NullPointerException"), Arguments.of(123, "false"), Arguments.of("APPLE", "false"));
//     }

//     private static Stream<Arguments> emptySetProvider() {
//         return Stream.of(Arguments.of("anyValue", "false"), Arguments.of(null, "false"));
//     }

//     private static Stream<Arguments> customComparatorProvider() {
//         NavigableSet<String> caseInsensitive = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
//         caseInsensitive.add("apple");
//         Comparator<Object> allEqual = (a, b) -> 0;
//         NavigableSet<Object> allEqualSet = new TreeSet<>(allEqual);
//         allEqualSet.add("first");
//         Comparator<Number> numericComp = (a, b) -> Double.compare(a.doubleValue(), b.doubleValue());
//         NavigableSet<Number> numericSet = new TreeSet<>(numericComp);
//         numericSet.add(5);
//         return Stream.of(Arguments.of("APPLE", "true", caseInsensitive), Arguments.of("anyString", "true", allEqualSet), Arguments.of(5L, "true", numericSet));
//     }

//     private static Stream<Arguments> classCastProvider() {
//         NavigableSet<Integer> intSet = new TreeSet<>();
//         intSet.add(1);
//         NavigableSet<Double> doubleSet = new TreeSet<>();
//         doubleSet.add(1.0);
//         return Stream.of(Arguments.of("someString", intSet), Arguments.of(5L, doubleSet));
//     }

//     private static void setNavSet(SealableNavigableSet<?> wrapper, NavigableSet<?> newNavSet) throws Exception {
//         Field f = SealableNavigableSet.class.getDeclaredField("navSet");
//         f.setAccessible(true);
//         f.set(wrapper, newNavSet);
//     }

    /**
     * Checks whether the set is currently sealed (read‑only).
     */
    private void checkMutable() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("Set is sealed and cannot be modified");
        }
    }

//     @Test
//     void containsReturnsTrueForExistingElement() {
//         assertTrue(set.contains(10));
//         assertTrue(set.contains(20));
//         assertTrue(set.contains(30));
//     }

//     @Test
//     void containsReturnsTrueForNullWhenAdded() {
//         assertTrue(set.contains(null));
//     }

//     @Test
//     void containsReturnsFalseForMissingElement() {
//         assertFalse(set.contains(99));
//     }

//     @Test
//     void containsReturnsFalseForDifferentType() {
//         assertFalse(set.contains("string"));
//     }

//     @Test
//     void containsWorksWhenSealed() {
//         sealedState = true;
//         assertTrue(set.contains(10));
//         assertFalse(set.contains(99));
//         assertTrue(set.contains(null));
//     }

//     @Test
//     void containsAfterRemovingElementReturnsFalse() {
//         assertTrue(set.contains(20));
//         set.remove(20);
//         assertFalse(set.contains(20));
//     }

//     @Test
//     void containsOnEmptySetReturnsFalse() {
//         SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(sealedSupplier);
//         assertFalse(empty.contains(10));
//         assertFalse(empty.contains(null));
//     }

//     @Test
//     void containsDoesNotAffectSealedState() {
//         sealedState = false;
//         assertFalse(set.contains(99));
//         assertFalse(sealedState);
//         sealedState = true;
//         assertTrue(set.contains(10));
//         assertTrue(sealedState);
//     }

//     @ParameterizedTest(name = "[basic] contains({0}) => {1}")
//     @MethodSource("basicDelegationProvider")
//     void basicDelegationTests(Object o, String expected) throws Exception {
//         SealableNavigableSet<String> s = new SealableNavigableSet<>(sealedSupplier);
//         s.add("apple");
//         if ("true".equals(expected)) {
//             assertTrue(s.contains(o));
//         } else if ("false".equals(expected)) {
//             assertFalse(s.contains(o));
//         } else {
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) Class.forName(expected);
//             assertThrows(ex, () -> s.contains(o));
//         }
//     }

//     @ParameterizedTest(name = "[empty] contains({0}) => {1}")
//     @MethodSource("emptySetProvider")
//     void emptySetBehaviorTests(Object o, String expected) throws Exception {
//         SealableNavigableSet<String> empty = new SealableNavigableSet<>(sealedSupplier);
//         if ("true".equals(expected)) {
//             assertTrue(empty.contains(o));
//         } else if ("false".equals(expected)) {
//             assertFalse(empty.contains(o));
//         } else {
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) Class.forName(expected);
//             assertThrows(ex, () -> empty.contains(o));
//         }
//     }

//     @Test
//     void stateMutationAddRemoveTests() {
//         SealableNavigableSet<String> s = new SealableNavigableSet<>(sealedSupplier);
//         s.add("pear");
//         assertTrue(s.contains("pear"));
//         s.remove("pear");
//         assertFalse(s.contains("pear"));
//     }

//     @ParameterizedTest(name = "[comparator] contains({0}) => {1}")
//     @MethodSource("customComparatorProvider")
//     void customComparatorTests(Object o, String expected, NavigableSet<?> customSet) throws Exception {
//         SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
//         setNavSet(wrapper, customSet);
//         if ("true".equals(expected)) {
//             assertTrue(wrapper.contains(o));
//         } else if ("false".equals(expected)) {
//             assertFalse(wrapper.contains(o));
//         } else {
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) Class.forName(expected);
//             assertThrows(ex, () -> wrapper.contains(o));
//         }
//     }

//     @ParameterizedTest(name = "[ClassCast] contains({0}) => ClassCastException")
//     @MethodSource("classCastProvider")
//     void classCastExceptionTests(Object o, NavigableSet<?> underlying) throws Exception {
//         SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
//         setNavSet(wrapper, underlying);
//         assertThrows(ClassCastException.class, () -> wrapper.contains(o));
//     }

//     @Test
//     void nullUnderlyingSetNPE() throws Exception {
//         SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
//         setNavSet(wrapper, null);
//         assertThrows(NullPointerException.class, () -> wrapper.contains("anyValue"));
//     }

//     @Test
//     void underlyingSetThrowsUnsupportedOperationException() throws Exception {
//         NavigableSet<Object> mockSet = mock(NavigableSet.class);
//         when(mockSet.contains(any())).thenThrow(new UnsupportedOperationException("not supported"));
//         SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
//         setNavSet(wrapper, mockSet);
//         assertThrows(UnsupportedOperationException.class, () -> wrapper.contains("test"));
//     }

//     @Override
//     public boolean add(E e) {
//         checkMutable();
//         return navSet.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        checkMutable();
        return navSet.remove(o);
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         checkMutable();
//         return navSet.addAll(c);
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        checkMutable();
        return navSet.retainAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        checkMutable();
        return navSet.removeAll(c);
    }

    @Override
    public void clear() {
        checkMutable();
        navSet.clear();
    }

//     @Override
//     public E pollFirst() {
//         checkMutable();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         checkMutable();
//         return navSet.pollLast();
//     }

    @Override
    public boolean contains(Object o) {
        return navSet.contains(o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return navSet.containsAll(c);
    }

    @Override
    public int size() {
        return navSet.size();
    }

    @Override
    public boolean isEmpty() {
        return navSet.isEmpty();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return navSet.iterator();
//     }

    @Override
    public Object[] toArray() {
        return navSet.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return navSet.toArray(a);
    }

//     @Override
//     public Comparator<? super E> comparator() {
//         return navSet.comparator();
//     }

//     @Override
//     public E first() {
//         return navSet.first();
//     }

//     @Override
//     public E last() {
//         return navSet.last();
//     }

//     @Override
//     public E lower(E e) {
//         return navSet.lower(e);
//     }

//     @Override
//     public E floor(E e) {
//         return navSet.floor(e);
//     }

//     @Override
//     public E ceiling(E e) {
//         return navSet.ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         return navSet.higher(e);
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // The view must also respect the sealed state, so we wrap it.
//         return new SealableNavigableSet<>(sealedSupplier, navSet.descendingSet().comparator()) {
// 
//             {
//                 // Directly replace the internal set with the descending view.
//                 this.navSet = SealableNavigableSet.this.navSet.descendingSet();
//             }
//         };
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.subSet(fromElement, fromInclusive, toElement, toInclusive).comparator()) {
// 
//             {
//                 this.navSet = SealableNavigableSet.this.navSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.headSet(toElement, inclusive).comparator()) {
// 
//             {
//                 this.navSet = SealableNavigableSet.this.navSet.headSet(toElement, inclusive);
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.tailSet(fromElement, inclusive).comparator()) {
// 
//             {
//                 this.navSet = SealableNavigableSet.this.navSet.tailSet(fromElement, inclusive);
//             }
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
    public boolean equals(Object o) {
        return navSet.equals(o);
    }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }

    @Override
    public String toString() {
        return navSet.toString();
    }
}