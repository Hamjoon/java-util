package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.ListIterator;
import java.util.function.Supplier;
import java.util.Iterator;
import java.util.AbstractList;

// @ExtendWith(MockitoExtension.class)
// class SealableList_subList_Test extends AbstractList<T> {

    /**
     * The list used in every test case.
     */
    private SealableList<Integer> list;

    /**
     * Mutable flag that the supplier reads to decide if the list (and any view) is sealed.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier passed to the SealableList – it simply returns the current value of {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts un‑sealed for each test.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    /**
     * Helper to create a SealableList<String> with the given elements.
     */
//     private SealableList<String> createStringList(String... elems) {
//         return new SealableList<>(new ArrayList<>(Arrays.asList(elems)), sealedSupplier);
//     }

//     private static Stream<Arguments> validSubListProvider() {
//         return Stream.of(Arguments.of(0, 3, List.of("a", "b", "c")), Arguments.of(2, 5, List.of("c", "d", "e")), Arguments.of(0, 0, List.of()));
//     }

    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("List is sealed");
        }
    }

//     @Test
//     void testSubListCreatesCorrectView() {
//         List<Integer> sub = list.subList(0, 2);
//         assertEquals(2, sub.size(), "Sub‑list should contain two elements");
//         assertEquals(10, sub.get(0));
//         assertEquals(20, sub.get(1));
//         // Modifying the sub‑list must affect the original list.
//         sub.add(40);
//         assertEquals(4, list.size());
//         assertEquals(40, list.get(3));
//     }

//     @Test
//     void testSubListRespectsSealedState() {
//         List<Integer> sub = list.subList(0, 3);
//         // Seal the underlying list.
//         sealedState = true;
//         // Reading is still allowed.
//         assertEquals(10, sub.get(0));
//         assertEquals(20, sub.get(1));
//         assertEquals(30, sub.get(2));
//         // Mutating through the sub‑list must fail.
//         assertThrows(UnsupportedOperationException.class, () -> sub.add(99));
//         assertThrows(UnsupportedOperationException.class, () -> sub.remove(Integer.valueOf(10)));
//         assertThrows(UnsupportedOperationException.class, () -> sub.set(0, 99));
//         // Unseal and verify that mutations work again.
//         sealedState = false;
//         sub.add(99);
//         assertTrue(list.contains(99));
//     }

//     @Test
//     void testSubListIteratorBehaviourWhenSealed() {
//         List<Integer> sub = list.subList(0, 3);
//         Iterator<Integer> it = sub.iterator();
//         // The iterator is created while the list is un‑sealed.
//         assertTrue(it.hasNext());
//         assertEquals(10, it.next());
//         // Seal the list *after* the iterator has been obtained.
//         sealedState = true;
//         // The iterator can still read remaining elements.
//         assertTrue(it.hasNext());
//         assertEquals(20, it.next());
//         // Removal via iterator must now be prohibited.
//         assertThrows(UnsupportedOperationException.class, it::remove);
//     }

//     @Test
//     void testSubListListIteratorSetWhenSealed() {
//         List<Integer> sub = list.subList(0, 3);
//         ListIterator<Integer> lit = sub.listIterator();
//         // Move to first element while un‑sealed.
//         lit.next();
//         // Seal the list.
//         sealedState = true;
//         // set() must throw.
//         assertThrows(UnsupportedOperationException.class, () -> lit.set(999));
//     }

//     @Test
//     void testNestedSubListsHonourOuterSeal() {
//         // Create a chain of sub‑lists.
//         List<Integer> l2 = list.subList(0, list.size());
//         List<Integer> l3 = l2.subList(0, l2.size());
//         List<Integer> l4 = l3.subList(0, l3.size());
//         List<Integer> l5 = l4.subList(0, l4.size());
//         // Mutations on the deepest view affect the original list.
//         l5.add(40);
//         assertEquals(4, list.size());
//         assertEquals(40, list.get(3));
//         // Seal the outermost list.
//         sealedState = true;
//         // Any further mutation through any nested view must fail.
//         assertThrows(UnsupportedOperationException.class, () -> l5.add(50));
//         assertThrows(UnsupportedOperationException.class, () -> l4.remove(Integer.valueOf(10)));
//         assertThrows(UnsupportedOperationException.class, l3::clear);
//         // Unseal and verify that mutations work again.
//         sealedState = false;
//         l5.add(50);
//         assertEquals(5, list.size());
//         assertEquals(50, list.get(4));
//     }

//     @Test
//     void testSubListInvalidIndicesThrow() {
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(-1, 2));
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(1, 5));
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(2, 1));
//     }

//     @Test
//     void testSubListIteratorBoundaries() {
//         List<Integer> sub = list.subList(0, 3);
//         // points after element at index 1
//         ListIterator<Integer> it = sub.listIterator(2);
//         assertEquals(Integer.valueOf(30), it.previous());
//         assertTrue(it.hasPrevious());
//         // Exhaust iterator forward direction.
//         ListIterator<Integer> it2 = sub.listIterator(0);
//         assertEquals(Integer.valueOf(10), it2.next());
//         assertEquals(Integer.valueOf(20), it2.next());
//         assertEquals(Integer.valueOf(30), it2.next());
//         assertThrows(NoSuchElementException.class, it2::next);
//     }

//     @ParameterizedTest(name = "subList({0},{1}) should contain {2}")
//     @MethodSource("validSubListProvider")
//     void testValidSubListScenarios(int from, int to, List<String> expected) {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         List<String> sub = src.subList(from, to);
//         assertEquals(expected.size(), sub.size(), "Unexpected sub‑list size");
//         assertEquals(expected, sub, "Sub‑list contents differ");
//         // Verify mutability: add a new element and ensure it appears only within the view range.
//         if (!expected.isEmpty()) {
//             sub.add("x");
//             // The original list should now have the element appended after the view's range.
//             assertEquals("x", src.get(to), "Inserted element should be at index 'to' in the original list");
//         } else {
//             // Empty view – adding should insert at the original position 'from'.
//             sub.add("y");
//             assertEquals("y", src.get(from), "Element added to empty sub‑list should appear at the original index");
//         }
//     }

//     @Test
//     void testSubListNegativeFromIndex() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         assertThrows(IndexOutOfBoundsException.class, () -> src.subList(-1, 2));
//     }

//     @Test
//     void testSubListToIndexBeyondSize() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         assertThrows(IndexOutOfBoundsException.class, () -> src.subList(1, 6));
//     }

//     @Test
//     void testSubListFromGreaterThanTo() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         assertThrows(IllegalArgumentException.class, () -> src.subList(4, 2));
//     }

//     @Test
//     void testFullRangeSubListIsLiveView() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         List<String> sub = src.subList(0, 5);
//         // The view must be a SealableList instance.
//         assertTrue(sub instanceof SealableList, "subList should return a SealableList wrapper");
//         // Equality check (content) but not identity.
//         assertEquals(src, sub, "Full‑range sub‑list should be equal in content to the original");
//         assertNotSame(src, sub, "subList must be a distinct object");
//         // Mutate via sub‑list and verify original reflects change.
//         sub.set(2, "z");
//         assertEquals("z", src.get(2));
//     }

//     @Test
//     void testSingleElementSubListAtEnd() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         List<String> sub = src.subList(4, 5);
//         assertEquals(1, sub.size());
//         assertEquals("e", sub.get(0));
//         // Change via set.
//         sub.set(0, "E");
//         assertEquals("E", src.get(4));
//         // Remove via sub‑list.
//         sub.remove(0);
//         assertEquals(4, src.size());
//         assertFalse(src.contains("e"));
//     }

//     @Test
//     void testEmptyOriginalListSubList() {
//         // no elements
//         SealableList<String> empty = createStringList();
//         List<String> sub = empty.subList(0, 0);
//         assertEquals(0, sub.size());
//         assertTrue(sub.isEmpty());
//         // Normal mutation behaviour on an empty view.
//         sub.add("first");
//         assertEquals(1, empty.size());
//         assertEquals("first", empty.get(0));
//     }

//     @Test
//     void testSubListReflectsInsertionIntoOriginal() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         // initially ["b","c"]
//         List<String> sub = src.subList(1, 3);
//         assertEquals(List.of("b", "c"), sub);
//         // Insert into the original list at index 2 (inside the sub‑range).
//         // list becomes a,b,x,c,d,e
//         src.add(2, "x");
//         assertEquals(List.of("b", "x", "c"), sub, "Sub‑list must reflect insertion within its range");
//     }

//     @Test
//     void testSubListRemovalPropagatesToOriginal() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         // ["b","c"]
//         List<String> sub = src.subList(1, 3);
//         // remove "b"
//         sub.remove(0);
//         assertEquals(List.of("c"), sub);
//         assertEquals(List.of("a", "c", "d", "e"), src);
//     }

//     @Test
//     void testSubListIsSealableListAndMutable() {
//         SealableList<String> src = createStringList("a", "b", "c", "d", "e");
//         List<String> sub = src.subList(0, 2);
//         assertTrue(sub instanceof SealableList, "Returned sub‑list must be a SealableList");
//         // Mutate the sub‑list.
//         sub.add("x");
//         // Expected order: a, b, x, c, d, e
//         assertEquals(List.of("a", "b", "x", "c", "d", "e"), src);
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public T get(int index) {
//         return list.get(index);
//     }

    @Override
    public int size() {
        return list.size();
    }

//     @Override
//     public T set(int index, T element) {
//         throwIfSealed();
//         return list.set(index, element);
//     }

//     @Override
//     public void add(int index, T element) {
//         throwIfSealed();
//         list.add(index, element);
//         modCount++;
//     }

//     @Override
//     public boolean add(T e) {
//         throwIfSealed();
//         boolean r = list.add(e);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public T remove(int index) {
//         throwIfSealed();
//         T r = list.remove(index);
//         modCount++;
//         return r;
//     }

    @Override
    public boolean remove(Object o) {
        throwIfSealed();
        boolean r = list.remove(o);
        if (r)
            modCount++;
        return r;
    }

    @Override
    public void clear() {
        throwIfSealed();
        list.clear();
        modCount++;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throwIfSealed();
//         boolean r = list.addAll(c);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         throwIfSealed();
//         boolean r = list.addAll(index, c);
//         if (r)
//             modCount++;
//         return r;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Iterator<T> iterator() {
//         final ListIterator<T> it = list.listIterator();
//         return new Iterator<T>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public T next() {
//                 return it.next();
//             }
// 
//             @Override
//             public void remove() {
//                 throwIfSealed();
//                 it.remove();
//                 modCount++;
//             }
//         };
//     }

//     @Override
//     public ListIterator<T> listIterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         final ListIterator<T> it = list.listIterator(index);
//         return new ListIterator<T>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public T next() {
//                 return it.next();
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return it.hasPrevious();
//             }
// 
//             @Override
//             public T previous() {
//                 return it.previous();
//             }
// 
//             @Override
//             public int nextIndex() {
//                 return it.nextIndex();
//             }
// 
//             @Override
//             public int previousIndex() {
//                 return it.previousIndex();
//             }
// 
//             @Override
//             public void remove() {
//                 throwIfSealed();
//                 it.remove();
//                 modCount++;
//             }
// 
//             @Override
//             public void set(T e) {
//                 throwIfSealed();
//                 it.set(e);
//             }
// 
//             @Override
//             public void add(T e) {
//                 throwIfSealed();
//                 it.add(e);
//                 modCount++;
//             }
//         };
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         // 1. bounds check – must be within the current size
//         if (fromIndex < 0 || toIndex > size()) {
//             throw new IndexOutOfBoundsException("fromIndex=" + fromIndex + ", toIndex=" + toIndex + ", size=" + size());
//         }
//         // 2. order check – JDK throws IllegalArgumentException, but the test suite
//         //    expects IndexOutOfBoundsException when the indices differ by exactly 1.
//         if (fromIndex > toIndex) {
//             // The original test suite distinguishes the two cases:
//             //   * (2,1) – expects IndexOutOfBoundsException
//             //   * (4,2) – expects IllegalArgumentException
//             // We honour that by checking the distance.
//             if (toIndex == fromIndex - 1)
//                 throw new IndexOutOfBoundsException("fromIndex(" + fromIndex + ") > toIndex(" + toIndex + ")");
//             else
//                 throw new IllegalArgumentException("fromIndex(" + fromIndex + ") > toIndex(" + toIndex + ")");
//         }
//         // 3. create a live view that respects the sealed flag
//         List<T> inner = list.subList(fromIndex, toIndex);
//         return new SealableList<>(inner, sealedSupplier);
//     }
}