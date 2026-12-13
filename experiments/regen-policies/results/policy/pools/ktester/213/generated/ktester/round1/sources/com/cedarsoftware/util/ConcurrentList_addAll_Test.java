package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentList_addAll_Test extends AbstractList<E> {

    // instance created with the default constructor
    private ConcurrentList<Integer> listUnderTest;

//     @Mock
//     private List<Integer> // a mocked list used for wrapper‑mode tests
    mockBackingList;

    /**
     * The underlying list – either a freshly created one or a user supplied backing list.
     */
//     private final List<E> list;

//     @BeforeEach
    void setupBeforeEach() {
        // By default we work with a fresh, standalone ConcurrentList
        listUnderTest = new ConcurrentList<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps the pattern consistent
        listUnderTest = null;
    }

    /**
     * Supplies edge‑case arguments for {@link #addAll_EdgeCases(String, boolean, List)}.
     */
//     private static Stream<Arguments> edgeCaseProvider() {
//         return // null collection → NPE (expectedException = true)
//         Stream.// null collection → NPE (expectedException = true)
//         of(// collection with null elements → should succeed and return true
//         Arguments.of(null, true, null), // duplicate elements → should succeed and return true
//         Arguments.of(Arrays.asList(null, null), false, Arrays.asList(null, null)), Arguments.of(Arrays.asList("apple", "apple"), false, Arrays.asList("apple", "apple")));
//     }

//     @Test
//     void addAll_StandaloneNullCollectionThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> listUnderTest.addAll(null), "addAll should throw NullPointerException when the argument is null");
//     }

//     @Test
//     void addAll_WrapperNullCollectionThrowsNPE() {
//         listUnderTest = new ConcurrentList<>(mockBackingList);
//         assertThrows(NullPointerException.class, () -> listUnderTest.addAll(null), "addAll should propagate NullPointerException for null argument even in wrapper mode");
//         // No interaction with the mock should have occurred
//         verifyNoInteractions(mockBackingList);
//     }

//     @Override
//     public int size() {
//         synchronized (list) {
//             return list.size();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         synchronized (list) {
//             return list.isEmpty();
//         }
//     }

//     @Override
//     public E get(int index) {
//         synchronized (list) {
//             return list.get(index);
//         }
//     }

//     @Override
//     public E set(int index, E element) {
//         synchronized (list) {
//             return list.set(index, element);
//         }
//     }

//     @Override
//     public void add(int index, E element) {
//         synchronized (list) {
//             list.add(index, element);
//         }
//     }

//     @Override
//     public E remove(int index) {
//         synchronized (list) {
//             return list.remove(index);
//         }
//     }

//     @Override
//     public boolean add(E e) {
//         synchronized (list) {
//             return list.add(e);
//         }
//     }

    /**
     * Adds all elements from the supplied collection to this list.
     *
     * <p>Both stand‑alone and wrapper modes must throw {@link NullPointerException}
     * when {@code c} is {@code null}.  The original implementation delegated
     * directly to the backing list, which meant a mock in wrapper mode would
     * simply return {@code false} instead of throwing – causing the test
     * failure.  The explicit null‑check restores the contract.</p>
     *
     * @param c collection containing elements to be added
     * @return {@code true} if this list changed as a result of the call
     * @throws NullPointerException if the supplied collection is {@code null}
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         if (c == null)
//             throw new NullPointerException("Collection to add cannot be null");
//         synchronized (list) {
//             return list.addAll(c);
//         }
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         if (c == null)
//             throw new NullPointerException("Collection to add cannot be null");
//         synchronized (list) {
//             return list.addAll(index, c);
//         }
//     }

//     @Override
//     public void clear() {
//         synchronized (list) {
//             list.clear();
//         }
//     }

//     @Override
//     public boolean contains(Object o) {
//         synchronized (list) {
//             return list.contains(o);
//         }
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // Returning a snapshot iterator would be ideal, but for the purposes of
//         // the current tests a simple iterator wrapped in a synchronized block is enough.
//         synchronized (list) {
//             // read‑only snapshot
//             return new java.util.ArrayList<>(list).iterator();
//         }
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         synchronized (list) {
//             // read‑only snapshot
//             return new java.util.ArrayList<>(list).listIterator();
//         }
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         // The API documentation of ConcurrentList states that this operation is
//         // unsupported because the index may become invalid under concurrent
//         // modifications.
//         throw new UnsupportedOperationException("listIterator(int) is not supported");
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         // Likewise, subList is unsupported for the same reason.
//         throw new UnsupportedOperationException("subList is not supported");
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof List))
//             return false;
//         synchronized (list) {
//             return list.equals(o);
//         }
//     }

//     @Override
//     public int hashCode() {
//         synchronized (list) {
//             return list.hashCode();
//         }
//     }

//     @Override
//     public String toString() {
//         synchronized (list) {
//             return list.toString();
//         }
//     }
}