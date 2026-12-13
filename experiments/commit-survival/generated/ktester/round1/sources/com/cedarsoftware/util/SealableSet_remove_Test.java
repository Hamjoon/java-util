package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SealableSet_remove_Test implements Set<T> {

    /**
     * The set under test.
     */
    private SealableSet<Integer> set;

    /**
     * Controls the sealed state supplied to the {@code SealableSet}.
     */
    private volatile boolean sealed = false;

    /**
     * Supplier that returns the current {@code sealed} flag.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealed;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test; start with a known collection of elements.
        set = new SealableSet<>(sealedSupplier);
        //         set.add("apple");
        //         set.add("orange");
        set.add(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        set = null;
        sealed = false;
    }

//     private static Stream<Arguments> unsealedRemoveProvider() {
//         return // element present → true
//         Stream.// element present → true
//         of(// element absent → false
//         Arguments.of("apple", true, "When the set is not sealed and the element \"apple\" is present, remove should delete the element and return true."), // null present → true
//         Arguments.of("banana", false, "When the set is not sealed and the element \"banana\" is absent, remove should leave the set unchanged and return false."), // null absent → false
//         Arguments.of(null, true, "When the set is not sealed and a null element is stored, remove(null) should remove the null entry and return true."), Arguments.of(null, false, "When the set is not sealed and it does not contain null, remove(null) should return false."));
//     }

//     private static Stream<Arguments> sealedRemoveProvider() {
//         return Stream.of(Arguments.of("apple", "When the set is sealed, any call to remove should throw IllegalStateException before delegating to the underlying set."), Arguments.of(null, "When the set is sealed, remove(null) must also throw IllegalStateException."));
//     }

    /**
     * Throws {@link IllegalStateException} if the set is currently sealed.
     */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("This set has been sealed and is now immutable");
        }
    }

//     @Test
//     void removeExistingElement_returnsTrue_andElementIsGone() {
//         assertTrue(set.remove(20), "remove should return true for an existing element");
//         assertFalse(set.contains(20), "set should no longer contain the removed element");
//     }

//     @Test
//     void removeNonExistingElement_returnsFalse_andSetUnchanged() {
//         int originalSize = set.size();
//         assertFalse(set.remove(99), "remove should return false when element is absent");
//         assertEquals(originalSize, set.size(), "size should be unchanged after failed removal");
//     }

//     @Test
//     void removeNullElement_returnsTrue_andNullIsGone() {
//         assertTrue(set.remove(null), "remove should succeed for a present null value");
//         assertFalse(set.contains(null), "null should no longer be present after removal");
//     }

//     @Test
//     void removeWhenSealed_throwsUnsupportedOperationException() {
//         // make the set read‑only
//         sealed = true;
//         assertThrows(UnsupportedOperationException.class, () -> set.remove(10), "remove should throw when the set is sealed");
//     }

//     @Test
//     void removeFromEmptySet_returnsFalse() {
//         // Empty the set first
//         set.clear();
//         assertEquals(0, set.size(), "pre‑condition: set must be empty");
//         assertFalse(set.remove(10), "remove on an empty set should return false");
//     }

    /**
     * Group: remove - unsealed set
     *
     * <p>Verifies normal behaviour when the set is mutable (not sealed).
     * The test is run for several inputs defined in the JSON spec.</p>
     */
//     @ParameterizedTest(name = "[{index}] remove({0}) → expected: {1}")
//     @MethodSource("unsealedRemoveProvider")
//     void remove_UnsealedSet(String elementToRemove, boolean expectedResult, String description) {
//         // Arrange: make sure the set is in the required pre‑condition.
//         // For the case where we expect {@code false} because the element is absent,
//         // we explicitly remove it if it happens to be present.
//         if (!expectedResult && set.contains(elementToRemove)) {
//             set.remove(elementToRemove);
//         }
//         // Act
//         boolean result = set.remove(elementToRemove);
//         // Assert
//         assertEquals(expectedResult, result, () -> "remove(" + elementToRemove + ") should return " + expectedResult + ". " + description);
//         // When removal succeeded, the element must no longer be present.
//         if (expectedResult) {
//             assertFalse(set.contains(elementToRemove), () -> "After successful removal, set must not contain " + elementToRemove);
//         }
//     }

    /**
     * Group: remove - sealed set
     *
     * <p>When the set is sealed it must reject any mutating operation.
     * The specification expects an {@link IllegalStateException}.</p>
     */
//     @ParameterizedTest(name = "[{index}] sealed remove({0}) → throws IllegalStateException")
//     @MethodSource("sealedRemoveProvider")
//     void remove_SealedSet_Throws(String elementToRemove, String description) {
//         // Arrange
//         // make the set read‑only
//         sealed = true;
//         // Act & Assert
//         assertThrows(IllegalStateException.class, () -> set.remove(elementToRemove), () -> "When the set is sealed, remove(" + elementToRemove + ") must throw IllegalStateException. " + description);
//     }

    /**
     * Group: remove - unsealed empty set
     *
     * <p>Removing from an empty, mutable set must simply return {@code false}
     * without throwing.</p>
     */
//     @Test
//     void remove_UnsealedEmptySet_ReturnsFalse() {
//         // Arrange: empty the set.
//         set.clear();
//         assertEquals(0, set.size(), "Pre‑condition: set must be empty");
//         // Act
//         boolean result = set.remove("anyValue");
//         // Assert
//         assertFalse(result, "remove on an empty set should return false");
//         assertEquals(0, set.size(), "Set must remain empty after failed removal");
//     }

//     @Override
//     public boolean add(T e) {
//         throwIfSealed();
//         return set.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        throwIfSealed();
        return set.remove(o);
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throwIfSealed();
//         return set.addAll(c);
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        throwIfSealed();
        return set.removeAll(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throwIfSealed();
        return set.retainAll(c);
    }

    @Override
    public void clear() {
        throwIfSealed();
        set.clear();
    }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean isEmpty() {
        return set.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return set.contains(o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         // The iterator itself does not allow modification, so we can return the
//         // backing iterator directly. Any attempt to modify via the iterator will
//         // result in an UnsupportedOperationException, which is acceptable.
//         return set.iterator();
//     }

    @Override
    public Object[] toArray() {
        return set.toArray();
    }

    @Override
    public <E> E[] toArray(E[] a) {
        return set.toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return set.containsAll(c);
    }

    @Override
    public boolean equals(Object o) {
        return set.equals(o);
    }

    @Override
    public int hashCode() {
        return set.hashCode();
    }

    @Override
    public String toString() {
        return set.toString();
    }
}