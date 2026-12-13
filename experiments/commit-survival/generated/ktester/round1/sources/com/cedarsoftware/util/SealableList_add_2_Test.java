package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableList_add_2_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts un‑sealed and with a known content.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // index 0
        list.add(10);
        // index 1
        list.add(20);
        // index 2
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference so GC can reclaim it; also reset seal state.
        list = null;
        sealedState = false;
    }

    private static Stream<Arguments> provideAddWhenNotSealed() {
        return Stream.of(// empty list, add at index 0
        Arguments.of(0, "A", Collections.emptyList(), Collections.singletonList("A")), // non‑empty list, insert in the middle
        Arguments.of(1, "X", Arrays.asList("A", "B"), Arrays.asList("A", "X", "B")));
    }

    @Test
    void addAtMiddleIndex_shiftsElementsAndIncreasesSize() {
        // given
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(20), list.get(1));
        // when
        // insert at index 1
        list.add(1, 15);
        // then
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(15), list.get(1));
        assertEquals(Integer.valueOf(20), list.get(2));
        assertEquals(Integer.valueOf(30), list.get(3));
    }

    @Test
    void addAtStartIndex_shiftsAllElements() {
        list.add(0, 5);
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(5), list.get(0));
        assertEquals(Integer.valueOf(10), list.get(1));
        assertEquals(Integer.valueOf(20), list.get(2));
        assertEquals(Integer.valueOf(30), list.get(3));
    }

    @Test
    void addAtEndIndex_isEquivalentToAppend() {
        // same as list.add(40)
        list.add(list.size(), 40);
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(40), list.get(3));
    }

    @Test
    void addAtInvalidNegativeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(-1, 99));
    }

    @Test
    void addAtIndexGreaterThanSize_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(5, 99));
    }

    @Test
    void addWhenSealed_throwsUnsupportedOperationException() {
        // seal the list
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> list.add(1, 99));
    }

    @Test
    void addNullElement_isAllowedWhenUnsealed() {
        // The contract of List permits null elements unless otherwise documented.
        list.add(1, null);
        assertEquals(4, list.size());
        assertNull(list.get(1));
    }

    @Test
    void addNullElementWhenSealed_throwsUnsupportedOperationException() {
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> list.add(0, null));
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] add index={0}, element={1}")
//     @MethodSource("provideAddWhenNotSealed")
//     void add_whenNotSealed(int index, String element, List<String> initial, List<String> expected) {
//         // given – a custom initial list (as Objects)
//         list = new SealableList<>(new ArrayList<>(initial), sealedSupplier);
//         assertEquals(initial.size(), list.size());
//         // when
//         list.add(index, element);
//         // then – verify final content and size
//         assertEquals(expected, list);
//         assertEquals(expected.size(), list.size());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void add_whenSealed_throwsIllegalStateException() {
//         // seal the list
//         sealedState = true;
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.add(0, "Z"));
//         // message defined in implementation (if any)
//         assertEquals("List is sealed", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] index={0}")
//     @CsvSource({ "-1, Neg", "5, TooLarge" })
//     void add_invalidIndex(int index, String element) {
//         assertThrows(IndexOutOfBoundsException.class, () -> list.add(index, element));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void add_atEnd_appendsElement() {
//         // list currently ["A","B"]; size = 2
//         list = new SealableList<>(new ArrayList<>(Arrays.asList("A", "B")), sealedSupplier);
//         list.add(2, "C");
//         assertEquals(Arrays.asList("A", "B", "C"), list);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void add_atStart_prependsElement() {
//         list = new SealableList<>(new ArrayList<>(Arrays.asList("A", "B")), sealedSupplier);
//         list.add(0, "Z");
//         assertEquals(Arrays.asList("Z", "A", "B"), list);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void add_nullElement_isAcceptedWhenUnsealed() {
//         list = new SealableList<>(new ArrayList<>(Arrays.asList("A", "B")), sealedSupplier);
//         list.add(1, null);
//         assertEquals(Arrays.asList("A", null, "B"), list);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void add_duplicateElement_isStoredTwice() {
//         list = new SealableList<>(new ArrayList<>(Arrays.asList("A", "B")), sealedSupplier);
//         // duplicate of element at index 0
//         list.add(1, "A");
//         assertEquals(Arrays.asList("A", "A", "B"), list);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void add_whenSealed_anyIndex_throwsIllegalStateExceptionBeforeIndexCheck() {
//         sealedState = true;
//         // Even though index 2 is equal to size, we expect IllegalStateException first
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.add(2, "Y"));
//         assertEquals("List is sealed", ex.getMessage());
//     }

    // -----------------------------------------------------------------
    @Test
    void add_underlyingListUnsupportedOperation_propagatesException() {
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("A", "B")));
        SealableList<String> sealedList = new SealableList<>(unmodifiable, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> sealedList.add(0, "X"));
    }

    // -----------------------------------------------------------------
    @Test
    void add_underlyingListClassCastException_propagatesException() {
        // Custom list that expects only String values; throws ClassCastException otherwise
        List rawList = new ArrayList<String>(Arrays.asList("A", "B"));
        List<String> wrapper = new List<String>() {

            @Override
            public int size() {
                return rawList.size();
            }

            @Override
            public boolean isEmpty() {
                return rawList.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return rawList.contains(o);
            }

            @Override
            public Iterator<String> iterator() {
                return rawList.iterator();
            }

            @Override
            public Object[] toArray() {
                return rawList.toArray();
            }

            @SuppressWarnings("unchecked")
            @Override
            public <T> T[] toArray(T[] a) {
                // rawList returns Object[], need an unchecked cast
                return (T[]) rawList.toArray(a);
            }

            @Override
            public boolean add(String e) {
                return rawList.add(e);
            }

            @Override
            public boolean remove(Object o) {
                return rawList.remove(o);
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return rawList.containsAll(c);
            }

            @Override
            public boolean addAll(Collection<? extends String> c) {
                return rawList.addAll(c);
            }

            @Override
            public boolean addAll(int index, Collection<? extends String> c) {
                return rawList.addAll(index, c);
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return rawList.removeAll(c);
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return rawList.retainAll(c);
            }

            @Override
            public void clear() {
                rawList.clear();
            }

            @Override
            public String get(int index) {
                return (String) rawList.get(index);
            }

            @Override
            public String set(int index, String element) {
                return (String) rawList.set(index, element);
            }

            @Override
            public void add(int index, String element) {
                rawList.add(index, element);
            }

            @Override
            public String remove(int index) {
                return (String) rawList.remove(index);
            }

            @Override
            public int indexOf(Object o) {
                return rawList.indexOf(o);
            }

            @Override
            public int lastIndexOf(Object o) {
                return rawList.lastIndexOf(o);
            }

            @Override
            public ListIterator<String> listIterator() {
                return rawList.listIterator();
            }

            @Override
            public ListIterator<String> listIterator(int index) {
                return rawList.listIterator(index);
            }

            @Override
            public List<String> subList(int fromIndex, int toIndex) {
                return rawList.subList(fromIndex, toIndex);
            }
        };
        SealableList<String> sealedList = new SealableList<>(wrapper, sealedSupplier);
        // Force a ClassCastException by inserting an Integer via raw List reference
        // bypass generics
        assertThrows(ClassCastException.class, () -> ((List) wrapper).add(1, 123));
        // The SealableList should also propagate the same exception
        assertThrows(ClassCastException.class, () -> sealedList.add(1, (String) (Object) 123));
    }

    // -----------------------------------------------------------------
    @Test
    void add_underlyingListNullPointerException_propagatesException() {
        // Custom list that throws NPE on null insertion
        List<String> nullRejecting = new AbstractList<String>() {

            private final List<String> backing = new ArrayList<>(Arrays.asList("A", "B"));

            @Override
            public String get(int index) {
                return backing.get(index);
            }

            @Override
            public int size() {
                return backing.size();
            }

            @Override
            public void add(int index, String element) {
                if (element == null) {
                    throw new NullPointerException("null not allowed");
                }
                backing.add(index, element);
            }
        };
        SealableList<String> sealedList = new SealableList<>(nullRejecting, sealedSupplier);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> sealedList.add(0, null));
        assertEquals("null not allowed", ex.getMessage());
    }
}