package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_add_Test implements NavigableSet<E> {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The instance under test – created for each test method.
     */
    private SealableNavigableSet<Integer> intSet;

    /**
     * The actual backing set used by the wrapper methods in this test class.
     */
//     private NavigableSet<E> navSet;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, unsealed set
        sealedState = false;
        set = new SealableNavigableSet<>(sealedSupplier);
        sealedState = false;
        sealedSupplier = () -> sealedState;
        intSet = new SealableNavigableSet<>(sealedSupplier);
        // initialise the test class's own navSet to an empty TreeSet to avoid NPEs in view methods
        navSet = new TreeSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary
        set = null;
        intSet = null;
        navSet = null;
    }

    /**
     * Provides basic add‑behaviour test data.
     */
    static Stream<Arguments> basicAddProvider() {
        return Stream.of(Arguments.of("alpha", true), Arguments.of("alpha", false));
    }

    /**
     * Throws {@link IllegalStateException} if the set is currently sealed.
     */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("This set has been sealed and is now immutable");
        }
    }

    @Test
    void addWhenUnsealedShouldSucceed() {
        assertTrue(intSet.add(10), "First addition of 10 should return true");
        assertTrue(intSet.contains(10), "Set should contain the newly added element");
        assertEquals(1, intSet.size(), "Size should reflect the added element");
    }

    @Test
    void addDuplicateWhenUnsealedShouldReturnFalse() {
        assertTrue(intSet.add(20), "Initial add should succeed");
        assertFalse(intSet.add(20), "Adding the same element again should return false");
        assertEquals(1, intSet.size(), "Size should not increase after duplicate add");
    }

    @Test
    void addNullWhenUnsealedShouldSucceed() {
        assertTrue(intSet.add(null), "Adding null should be allowed and return true");
        assertTrue(intSet.contains(null), "Set should contain null after addition");
        assertEquals(1, intSet.size(), "Size should count the null element");
    }

    @Test
    void addWhenSealedShouldThrowUnsupportedOperationException() {
        // seal the set
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> intSet.add(30), "Adding while sealed must throw UnsupportedOperationException");
    }

    @Test
    void addAfterSealingAndUnsealingShouldRespectCurrentState() {
        // Add while unsealed
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        // Seal and verify add fails
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> intSet.add(3));
        // Unseal again and verify add works
        sealedState = false;
        assertTrue(intSet.add(3), "After unsealing, add should succeed");
        assertTrue(intSet.contains(3));
        assertEquals(3, intSet.size());
    }

    @Test
    void addMultipleElementsAndVerifyReturnValues() {
        assertTrue(intSet.add(5), "First addition of 5 should return true");
        assertTrue(intSet.add(10), "First addition of 10 should return true");
        assertFalse(intSet.add(5), "Second addition of 5 should return false");
        assertTrue(intSet.contains(5));
        assertTrue(intSet.contains(10));
        assertEquals(2, intSet.size(), "Set size should reflect only unique elements");
    }

    /* --------------------------------------------------------------------- *
     *  Helper to inject a custom underlying NavigableSet via reflection.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <T> void injectUnderlyingSet(SealableNavigableSet<T> wrapper, NavigableSet<T> underlying) {
        try {
            Field f = SealableNavigableSet.class.getDeclaredField("navSet");
            f.setAccessible(true);
            f.set(wrapper, underlying);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject underlying set", e);
        }
    }

    @ParameterizedTest(name = "[{index}] add ''{0}'' to unsealed set → expect {1}")
    @MethodSource("basicAddProvider")
    void addBasicBehavior_StringSet(String element, boolean expectedResult) {
        // Underlying set: natural‑ordering TreeSet (null not allowed)
        NavigableSet<String> underlying = new TreeSet<>();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        boolean result = set.add(element);
        assertEquals(expectedResult, result, "add('" + element + "') should return " + expectedResult);
    }

    @Test
    void addWhenSealed_ShouldThrowIllegalStateException() {
        // Underlying set: any NavigableSet – we use TreeSet<String>
        NavigableSet<String> underlying = new TreeSet<>();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        // seal the set
        sealedState = true;
        assertThrows(IllegalStateException.class, () -> set.add("beta"), "When sealed, add(E) must throw IllegalStateException before delegating");
    }

    @Test
    void addNullToTreeSetWithoutNullSupport_ShouldPropagateNullPointerException() {
        // TreeSet with natural ordering does not accept null
        NavigableSet<String> underlying = new TreeSet<>();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        assertThrows(NullPointerException.class, () -> set.add(null), "NullPointerException from underlying TreeSet must be propagated");
    }

    @Test
    void addNullWhenUnderlyingSetAllowsNull_ShouldReturnTrue() {
        // TreeSet with Comparator.nullsFirst permits null
        Comparator<String> nullFriendly = Comparator.nullsFirst(Comparator.naturalOrder());
        NavigableSet<String> underlying = new TreeSet<>(nullFriendly);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        assertTrue(set.add(null), "Adding null to a null‑friendly set should succeed");
        assertTrue(set.contains(null), "Set must contain the null element after addition");
        assertEquals(1, set.size(), "Size should reflect the added null element");
    }

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void addIncompatibleType_ShouldPropagateClassCastException() {
        // Underlying set expects String values
        NavigableSet<String> underlying = new TreeSet<>();
        // raw to bypass compile‑time check
        SealableNavigableSet rawSet = new SealableNavigableSet(sealedSupplier);
        injectUnderlyingSet(rawSet, underlying);
        // 123 is an Integer, not a String
        assertThrows(ClassCastException.class, () -> rawSet.add(123), "Adding an element of incompatible type must propagate ClassCastException");
    }

    @Test
    void addToUnmodifiableNavigableSet_ShouldThrowUnsupportedOperationException() {
        // Wrap a TreeSet with Collections.unmodifiableNavigableSet
        NavigableSet<String> modifiable = new TreeSet<>();
        NavigableSet<String> unmodifiable = Collections.unmodifiableNavigableSet(modifiable);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> set.add("gamma"), "Adding to an unmodifiable underlying set must throw UnsupportedOperationException");
    }

    @Test
    void sealedStateShouldPreemptNullCheck() {
        // Underlying set that would accept null (nullsFirst comparator)
        Comparator<String> nullFriendly = Comparator.nullsFirst(Comparator.naturalOrder());
        NavigableSet<String> underlying = new TreeSet<>(nullFriendly);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        // seal the set
        sealedState = true;
        assertThrows(IllegalStateException.class, () -> set.add(null), "When sealed, add(null) must throw IllegalStateException before any null handling");
    }

    @Test
    void addElementRejectedByComparator_ShouldPropagateIllegalArgumentException() {
        // Comparator that refuses the value "forbidden"
        Comparator<String> rejectingComparator = (a, b) -> {
            if ("forbidden".equals(a) || "forbidden".equals(b)) {
                throw new IllegalArgumentException("Forbidden value");
            }
            return a.compareTo(b);
        };
        NavigableSet<String> underlying = new TreeSet<>(rejectingComparator);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        assertThrows(IllegalArgumentException.class, () -> set.add("forbidden"), "Comparator‑based IllegalArgumentException must be propagated");
    }

//     @Override
//     public boolean add(E e) {
//         throwIfSealed();
//         return navSet.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        throwIfSealed();
        return navSet.remove(o);
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         throwIfSealed();
//         return navSet.addAll(c);
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        throwIfSealed();
        return navSet.retainAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throwIfSealed();
        return navSet.removeAll(c);
    }

    @Override
    public void clear() {
        throwIfSealed();
        navSet.clear();
    }

//     @Override
//     public E pollFirst() {
//         throwIfSealed();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         throwIfSealed();
//         return navSet.pollLast();
//     }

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
//     public Iterator<E> iterator() {
//         return Collections.unmodifiableSortedSet(navSet).iterator();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         SealableNavigableSet<E> view = new SealableNavigableSet<>(sealedSupplier);
//         injectUnderlyingSet(view, navSet.descendingSet());
//         return view;
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return Collections.unmodifiableSortedSet(navSet.descendingSet()).iterator();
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

    @Override
    public int size() {
        return navSet.size();
    }

    @Override
    public boolean isEmpty() {
        return navSet.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return navSet.contains(o);
    }

//     @Override
//     public Object[] toArray() {
//         return navSet.toArray(a);
//     }

    @Override
    public <T> T[] toArray(T[] a) {
        return navSet.toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return navSet.containsAll(c);
    }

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