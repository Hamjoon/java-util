package com.cedarsoftware.util;

import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Collection;
import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
// class SealableList_clear_Test implements List<T> {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a fresh, un‑sealed list containing three elements.
        sealedState = false;
//         list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

//     private static Stream<Arguments> provideNormalUnsealedScenarios() {
//         return Stream.of(Arguments.of("list contains several non‑null elements", List.of(1, 2, 3)), Arguments.of("list is already empty", Collections.emptyList()), Arguments.of("list contains null elements mixed with non‑null", List.of(5, null, 7, null)), Arguments.of("multiple clear calls on an already empty list", Collections.emptyList()));
//     }

    /**
     * Helper that throws {@code IllegalStateException} when the list is sealed.
     */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("This list has been sealed and is now immutable");
        }
    }

//     @Test
//     void clearRemovesAllElementsWhenUnsealed() {
//         // Pre‑condition: list has three elements.
//         assertEquals(3, list.size());
//         assertFalse(list.isEmpty());
//         // Exercise the method under test.
//         list.clear();
//         // Verify that the list is now empty.
//         assertTrue(list.isEmpty());
//         assertEquals(0, list.size());
//         // Adding after a clear should still work while unsealed.
//         list.add(100);
//         assertEquals(1, list.size());
//         assertTrue(list.contains(100));
//     }

//     @Test
//     void clearThrowsWhenSealed() {
//         // Seal the list.
//         sealedState = true;
//         // Expect an IllegalStateException when clear() is invoked.
//         assertThrows(IllegalStateException.class, () -> list.clear());
//         // Verify that the original elements are still present.
//         assertEquals(3, list.size());
//         assertTrue(list.contains(10));
//         assertTrue(list.contains(20));
//         assertTrue(list.contains(30));
//     }

//     @Test
//     void clearWorksAfterToggleSealState() {
//         // First clear while unsealed.
//         list.clear();
//         assertTrue(list.isEmpty());
//         // Re‑populate the list.
//         list.add(1);
//         list.add(2);
//         assertEquals(2, list.size());
//         // Seal the list and attempt clear – should fail.
//         sealedState = true;
//         assertThrows(IllegalStateException.class, () -> list.clear());
//         // Unseal and clear again – should succeed.
//         sealedState = false;
//         list.clear();
//         assertTrue(list.isEmpty());
//         assertEquals(0, list.size());
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideNormalUnsealedScenarios")
//     void clearNormalUnsealed(String description, List<Integer> initialContent) {
//         // Arrange: replace the list's content according to the scenario.
//         // ensure empty before we set up the scenario
//         list.clear();
//         for (Integer i : initialContent) {
//             list.add(i);
//         }
//         // Act
//         list.clear();
//         // Assert
//         assertTrue(list.isEmpty(), "List should be empty after clear()");
//         assertEquals(0, list.size(), "Size must be 0 after clear()");
//         Iterator<Integer> it = list.iterator();
//         assertFalse(it.hasNext(), "Iterator should have no elements after clear()");
//     }

//     @Test
//     void clearThrowsWhenSealedAndNonEmpty() {
//         // Arrange: seal the list while it still holds elements.
//         sealedState = true;
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.clear(), "clear() must throw IllegalStateException when sealed");
//         assertNotNull(ex.getMessage());
//         // Verify that the underlying data is untouched.
//         assertEquals(3, list.size());
//         assertTrue(list.containsAll(List.of(10, 20, 30)));
//     }

//     @Test
//     void clearThrowsWhenSealedAndAlreadyEmpty() {
//         // Arrange: make the list empty then seal it.
//         list.clear();
//         sealedState = true;
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.clear(), "clear() must still throw IllegalStateException when sealed even if empty");
//         assertNotNull(ex.getMessage());
//         // List must remain empty.
//         assertTrue(list.isEmpty());
//         assertEquals(0, list.size());
//     }

//     @Test
//     void clearPropagatesUnsupportedOperationExceptionFromBackingList() {
//         // Arrange: construct SealableList with an unmodifiable list.
//         List<Integer> backing = Collections.unmodifiableList(new ArrayList<>(List.of(1, 2, 3)));
//         SealableList<Integer> unmodifiable = new SealableList<>(backing, sealedSupplier);
//         // Act & Assert
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, unmodifiable::clear, "clear() should propagate UnsupportedOperationException from the backing list");
//         assertNotNull(ex.getMessage());
//         // Verify that the backing list still contains its elements.
//         assertEquals(3, unmodifiable.size());
//         assertTrue(unmodifiable.containsAll(List.of(1, 2, 3)));
//     }

//     @Test
//     void clearThrowsNullPointerExceptionWhenInternalListIsNull() throws Exception {
//         // Arrange: use reflection to nullify the private 'list' field.
//         Field listField = SealableList.class.getDeclaredField("list");
//         listField.setAccessible(true);
//         listField.set(list, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> list.clear(), "clear() should throw NullPointerException when internal list is null");
//     }

//     @Override
//     public boolean add(T e) {
//         throwIfSealed();
//         return list.add(e);
//     }

    @Override
    public void clear() {
        throwIfSealed();
        try {
            list.clear();
        } catch (UnsupportedOperationException e) {
            // Provide a non‑null message as required by the test suite.
            throw new UnsupportedOperationException("Underlying list does not support clear operation", e);
        }
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return list.contains(o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         return list.iterator();
//     }

    @Override
    public Object[] toArray() {
        return list.toArray();
    }

    @Override
    public <U> U[] toArray(U[] a) {
        return list.toArray(a);
    }

    @Override
    public boolean remove(Object o) {
        throwIfSealed();
        return list.remove(o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return list.containsAll(c);
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throwIfSealed();
//         return list.addAll(c);
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         throwIfSealed();
//         return list.addAll(index, c);
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        throwIfSealed();
        return list.removeAll(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throwIfSealed();
        return list.retainAll(c);
    }

//     @Override
//     public T get(int index) {
//         return list.get(index);
//     }

//     @Override
//     public T set(int index, T element) {
//         throwIfSealed();
//         return list.set(index, element);
//     }

//     @Override
//     public void add(int index, T element) {
//         throwIfSealed();
//         list.add(index, element);
//     }

//     @Override
//     public T remove(int index) {
//         throwIfSealed();
//         return list.remove(index);
//     }

    @Override
    public int indexOf(Object o) {
        return list.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return list.lastIndexOf(o);
    }

//     @Override
//     public ListIterator<T> listIterator() {
//         return list.listIterator();
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         return list.listIterator(index);
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         return list.subList(fromIndex, toIndex);
//     }

    @Override
    public boolean equals(Object o) {
        return list.equals(o);
    }

    @Override
    public int hashCode() {
        return list.hashCode();
    }
}