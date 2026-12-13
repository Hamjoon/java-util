package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentList_get_Test extends AbstractList<E> {

    /**
     * real objects used for “happy‑path” tests **
     */
//     private List<Integer> realList;

    private ConcurrentList<Integer> realConcurrentList;

    /**
     * mock objects used to verify delegation **
     */
//     @Mock
//     private List<Integer> mockList;

    private ConcurrentList<Integer> mockConcurrentList;

    /**
     * The underlying list – may be {@code null} when the wrapper is constructed with a null argument.
     */
//     private final List<E> list;

    /**
     * Private lock used when {@code list == null} (so we can still synchronize).
     */
    private final Object nullLock = new Object();

    /**
     * called before each test method **
     */
//     @BeforeEach
    void setupBeforeEach() {
        // initialise real list and wrapper
//         realList = new ArrayList<>();
        realConcurrentList = new ConcurrentList<>(realList);
        // initialise mock and wrapper around it
//         MockitoAnnotations.openMocks(this);
        mockConcurrentList = new ConcurrentList<>(mockList);
    }

    /**
     * called after each test method **
     */
//     @AfterEach
    void teardownAfterEach() {
        // reset mock interactions so that each test starts clean
        reset(mockList);
    }

//     private static Stream<Arguments> normalBehaviorProvider() {
//         return Stream.of(Arguments.of(0, "first"), Arguments.of(2, "third"), Arguments.of(4, "fifth"));
//     }

//     private static Stream<Arguments> boundaryConditionProvider() {
//         // size == 5, so index == size is invalid
//         return Stream.of(Arguments.of(-1), Arguments.of(5), Arguments.of(6));
//     }

    /**
     * Helper to obtain the lock object – either the list itself or the private nullLock.
     */
    private Object lock() {
        return (list != null) ? list : nullLock;
    }

    /**
     * Checks that the underlying list is not {@code null} and throws NPE with a clear message.
     */
    private void requireNonNullList() {
        if (list == null)
            throw new NullPointerException("List cannot be null");
    }

    /**
     * 1. Basic functionality – get returns the element at the supplied index **
     */
//     @Test
//     void getReturnsElementFromUnderlyingList() {
//         // given
//         realConcurrentList.addAll(Arrays.asList(10, 20, 30));
//         // when
//         Integer result = (Integer) realConcurrentList.get(1);
//         // then
//         assertEquals(20, result, "get(1) should return the element stored at index 1");
//     }

    /**
     * 2. Delegation – the call is forwarded to the wrapped List **
     */
//     @Test
//     void getDelegatesToWrappedList() {
//         // given
//         when(mockList.get(0)).thenReturn(42);
//         // when
//         Integer result = mockConcurrentList.get(0);
//         // then
//         assertEquals(42, result, "ConcurrentList should return whatever the wrapped list returns");
//         verify(mockList, times(1)).get(0);
//     }

    /**
     * 3. Propagation of IndexOutOfBoundsException from the wrapped list **
     */
//     @Test
//     void getPropagatesIndexOutOfBoundsException() {
//         // given
//         when(mockList.get(5)).thenThrow(new IndexOutOfBoundsException("index 5 out of bounds"));
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> mockConcurrentList.get(5), "ConcurrentList.get should propagate IndexOutOfBoundsException from the underlying list");
//         verify(mockList, times(1)).get(5);
//     }

    /**
     * 4. get on an empty list should behave like a normal List (throw IOBE) **
     */
//     @Test
//     void getFromEmptyListThrowsException() {
//         // given – realConcurrentList is empty
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> realConcurrentList.get(0), "Calling get on an empty ConcurrentList should throw IndexOutOfBoundsException");
//     }

    /**
     * Empty list handling – already covered, but kept for completeness **
     */
//     @Test
//     void getFromEmptyListThrowsException_JsonCase() {
//         assertThrows(IndexOutOfBoundsException.class, () -> realConcurrentList.get(0), "Calling get(0) on an empty ConcurrentList must throw IndexOutOfBoundsException");
//     }

    /**
     * Null underlying list – constructor receives null **
     */
//     @Test
//     void getWithNullUnderlyingListThrowsNPE() {
//         // given a ConcurrentList wrapping a null list
//         ConcurrentList<String> nullListWrapper = new ConcurrentList<>(null);
//         // when / then
//         assertThrows(NullPointerException.class, () -> nullListWrapper.get(0), "Instantiating ConcurrentList with a null internal list should cause NPE on get()");
//     }

    /**
     * Supplier exception propagation – underlying list throws IllegalStateException **
     */
//     @Test
//     void getPropagatesIllegalStateExceptionFromUnderlyingList() {
//         // given: mock configured to throw IllegalStateException
//         when(mockList.get(0)).thenThrow(new IllegalStateException("illegal state"));
//         // when / then
//         assertThrows(IllegalStateException.class, () -> mockConcurrentList.get(0), "ConcurrentList.get must propagate IllegalStateException from the wrapped list");
//         verify(mockList, times(1)).get(0);
//     }

    /**
     * ---------------------------------------------------------------------- *
     */
//     @Override
//     public E get(int index) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.get(index);
//         }
//     }

//     @Override
//     public int size() {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.size();
//         }
//     }

//     @Override
//     public boolean add(E e) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.add(e);
//         }
//     }

//     @Override
//     public void add(int index, E element) {
//         requireNonNullList();
//         synchronized (lock()) {
//             list.add(index, element);
//         }
//     }

//     @Override
//     public E remove(int index) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.remove(index);
//         }
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.addAll(c);
//         }
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.addAll(index, c);
//         }
//     }

//     @Override
//     public void clear() {
//         requireNonNullList();
//         synchronized (lock()) {
//             list.clear();
//         }
//     }

//     @Override
//     public boolean contains(Object o) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.contains(o);
//         }
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.containsAll(c);
//         }
//     }

//     @Override
//     public int indexOf(Object o) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.indexOf(o);
//         }
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.lastIndexOf(o);
//         }
//     }

    /**
     * Returns a read‑only snapshot iterator – safe for concurrent use.
     */
//     @Override
//     public Iterator<E> iterator() {
//         requireNonNullList();
//         // Snapshot the current contents
//         List<E> snapshot;
//         synchronized (lock()) {
//             snapshot = new ArrayList<>(list);
//         }
//         return Collections.unmodifiableList(snapshot).iterator();
//     }

    /**
     * Returns a read‑only snapshot list iterator – safe for concurrent use.
     */
//     @Override
//     public ListIterator<E> listIterator() {
//         requireNonNullList();
//         List<E> snapshot;
//         synchronized (lock()) {
//             snapshot = new ArrayList<>(list);
//         }
//         return Collections.unmodifiableList(snapshot).listIterator();
//     }

    /**
     * The indexed list iterator is not supported (as documented).
     */
//     @Override
//     public ListIterator<E> listIterator(int index) {
//         throw new UnsupportedOperationException("listIterator(int) is not supported in ConcurrentList");
//     }

    /**
     * The sub‑list view is not supported (as documented).
     */
//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         throw new UnsupportedOperationException("subList(int,int) is not supported in ConcurrentList");
//     }

    /**
     * Equality and hashCode delegate to the underlying list (when present).
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof List))
//             return false;
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.equals(o);
//         }
//     }

//     @Override
//     public int hashCode() {
//         requireNonNullList();
//         synchronized (lock()) {
//             return list.hashCode();
//         }
//     }

    /**
     * toString delegates to the underlying list for readability.
     */
//     @Override
//     public String toString() {
//         if (list == null)
//             return "null";
//         synchronized (lock()) {
//             return list.toString();
//         }
//     }
}