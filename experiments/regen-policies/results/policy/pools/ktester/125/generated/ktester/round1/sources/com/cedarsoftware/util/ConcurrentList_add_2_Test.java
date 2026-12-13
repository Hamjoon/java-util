package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_add_2_Test {

    /**
     * fields used by the tests **
     */
    private ConcurrentList<Integer> standaloneList;

    @Mock
    private List<Integer> // injected by Mockito
    mockedBackingList;

    /**
     * Helper data structures for parameterised tests **
     */
    static class NormalOpCase {

        final int index;

        // using Integer for simplicity
        final Integer element;

        final String description;

        NormalOpCase(int index, Integer element, String description) {
            this.index = index;
            this.element = element;
            this.description = description;
        }
    }

    /**
     * Custom object insertion **
     */
    static class CustomObj {

        final int id;

        CustomObj(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomObj) && ((CustomObj) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomObj(" + id + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh standalone list for the “real” behaviour tests
        standaloneList = new ConcurrentList<>();
        // Mockito will initialise mockedBackingList automatically (because of @Mock + @ExtendWith)
    }

    /**
     * Normal operation – begin, middle, end, null element **
     */
    static Stream<NormalOpCase> normalOpProvider() {
        // start with a non‑empty list [10,20,30]
        // index 0 -> insert at beginning
        // index list.size() -> append
        // index 1 with null -> insert null in middle
        return Stream.of(new NormalOpCase(0, 5, "Add element at the beginning of a non‑empty list."), new NormalOpCase(3, 40, "Add element at index equal to current size (append)."), new NormalOpCase(1, null, "Add a null element into a list that permits nulls."));
    }

    @Test
    void addAtStartMiddleAndEnd_Standalone() {
        // start
        standaloneList.add(0, 0);
        assertIterableEquals(List.of(0), standaloneList, "After adding at start");
        // middle – first add a few more elements to have a middle position
        // list is now [0,2]
        standaloneList.add(1, 2);
        // list becomes [0,1,2]
        standaloneList.add(1, 1);
        assertIterableEquals(List.of(0, 1, 2), standaloneList, "After adding in the middle");
        // end
        standaloneList.add(3, 3);
        assertIterableEquals(List.of(0, 1, 2, 3), standaloneList, "After adding at the end");
    }

    @Test
    void addMultipleElementsAtVariousIndexes_Standalone() {
        // initialise with a known sequence
        standaloneList.addAll(Arrays.asList(1, 3, 4));
        // add at the beginning
        standaloneList.add(0, 0);
        assertIterableEquals(List.of(0, 1, 3, 4), standaloneList);
        // add in the middle
        standaloneList.add(2, 2);
        assertIterableEquals(List.of(0, 1, 2, 3, 4), standaloneList);
        // add at the tail
        standaloneList.add(5, 5);
        assertIterableEquals(List.of(0, 1, 2, 3, 4, 5), standaloneList);
    }

    @Test
    void addWithInvalidIndex_Standalone_ThrowsException() {
        // list is empty – any index other than 0 is illegal
        assertThrows(IndexOutOfBoundsException.class, () -> standaloneList.add(1, 99));
    }

    @Test
    void add_DelegatesToUnderlyingList() {
        // Arrange – wrap the mocked list
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(mockedBackingList);
        // make the mock behave like a normal list for the purpose of this test
        // (the return value of List.add(int,E) is void, so we just let it do nothing)
        doNothing().when(mockedBackingList).add(anyInt(), anyInt());
        // Act
        wrapped.add(2, 99);
        // Assert – the underlying list received exactly one call with the same arguments
        verify(mockedBackingList, times(1)).add(2, 99);
    }

    @Test
    void add_WhenUnderlyingListThrows_ExceptionPropagates() {
        // Arrange – make the mock throw an exception for a specific index
        doThrow(new IndexOutOfBoundsException("bad index")).when(mockedBackingList).add(eq(5), anyInt());
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(mockedBackingList);
        // Act & Assert
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> wrapped.add(5, 42));
        assertEquals("bad index", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("normalOpProvider")
    void add_NormalOperation_Standalone(NormalOpCase tc) {
        // arrange a list with three elements
        standaloneList.addAll(Arrays.asList(10, 20, 30));
        // act
        standaloneList.add(tc.index, tc.element);
        // assert size increment
        assertEquals(4, standaloneList.size(), "Size should increase by 1");
        // verify element position
        assertEquals(tc.element, standaloneList.get(tc.index), "Element should be at the requested index");
    }

    /**
     * Boundary conditions **
     */
    @Test
    void add_ToEmptyListAtZero_Boundary() {
        // empty list, add at index 0
        standaloneList.add(0, 99);
        assertIterableEquals(List.of(99), standaloneList);
        assertEquals(1, standaloneList.size());
    }

    @Test
    void add_AtPenultimatePosition_Boundary() {
        // initialise with three elements
        standaloneList.addAll(Arrays.asList(1, 2, 3));
        // penultimate index = size - 1 = 2
        standaloneList.add(2, 99);
        assertIterableEquals(List.of(1, 2, 99, 3), standaloneList);
        assertEquals(4, standaloneList.size());
    }

    /**
     * Exception cases – negative index and index > size **
     */
    @Test
    void add_NegativeIndex_ThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> standaloneList.add(-1, 5));
    }

    @Test
    void add_IndexGreaterThanSize_ThrowsIndexOutOfBoundsException() {
        // list size = 0, valid index = 0 only
        assertThrows(IndexOutOfBoundsException.class, () -> standaloneList.add(1, 5));
    }

    /**
     * Insert at near‑end (size‑2) **
     */
    @Test
    void add_NearEnd_Positioning() {
        // need at least three elements
        standaloneList.addAll(Arrays.asList(0, 1, 2, 3));
        // size 4 -> index 2
        int targetIdx = standaloneList.size() - 2;
        standaloneList.add(targetIdx, 99);
        // expected: 0,1,99,2,3
        assertIterableEquals(List.of(0, 1, 99, 2, 3), standaloneList);
    }

    /**
     * Duplicate element insertion **
     */
    @Test
    void add_DuplicateElement_RetainsBoth() {
        standaloneList.addAll(Arrays.asList(1, 2, 3));
        // "dup" is represented by integer 2 which already exists
        standaloneList.add(1, 2);
        // list should now be [1,2,2,3]
        assertIterableEquals(List.of(1, 2, 2, 3), standaloneList);
        assertEquals(4, standaloneList.size());
    }

    /**
     * Add after clear **
     */
    @Test
    void add_AfterClear_BehavesLikeFreshList() {
        standaloneList.addAll(Arrays.asList(10, 20));
        standaloneList.clear();
        assertTrue(standaloneList.isEmpty(), "List should be empty after clear");
        standaloneList.add(0, 42);
        assertIterableEquals(List.of(42), standaloneList);
        assertEquals(1, standaloneList.size());
    }

    @Test
    void add_CustomObject_IsStoredAndRetrievable() {
        ConcurrentList<CustomObj> list = new ConcurrentList<>();
        CustomObj obj = new CustomObj(42);
        list.add(0, obj);
        assertEquals(1, list.size());
        assertEquals(obj, list.get(0));
        // also ensure that a different but equal object is considered equal
        assertEquals(new CustomObj(42), list.get(0));
    }

    /**
     * Index far beyond size (Integer.MAX_VALUE) **
     */
    @Test
    void add_IndexFarBeyondSize_ThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> standaloneList.add(Integer.MAX_VALUE, 1));
    }

    /**
     * Concurrent adds from multiple threads **
     */
    @Test
    void add_ConcurrentThreads_NoDataLossOrCMEs() throws Exception {
        // start with known elements
        standaloneList.addAll(Arrays.asList(0, 1, 2));
        int originalSize = standaloneList.size();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Runnable task1 = () -> {
            ready.countDown();
            try {
                start.await();
            } catch (InterruptedException ignored) {
            }
            // insert at index 0
            standaloneList.add(0, -1);
        };
        Runnable task2 = () -> {
            ready.countDown();
            try {
                start.await();
            } catch (InterruptedException ignored) {
            }
            // insert at the end (size may have changed, but we capture size before start)
            standaloneList.add(originalSize, 99);
        };
        exec.submit(task1);
        exec.submit(task2);
        // wait until both threads are ready
        ready.await();
        // let them run concurrently
        start.countDown();
        exec.shutdown();
        assertTrue(exec.awaitTermination(5, TimeUnit.SECONDS), "Threads did not finish in time");
        // verify size increased by 2
        assertEquals(originalSize + 2, standaloneList.size());
        // both elements must be present (order not guaranteed)
        assertTrue(standaloneList.contains(-1), "List must contain element added by thread1");
        assertTrue(standaloneList.contains(99), "List must contain element added by thread2");
    }

    /**
     * UnsupportedOperationException when underlying list is unmodifiable **
     */
    @Test
    void add_WrapUnmodifiableList_ThrowsUnsupportedOperationException() {
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> wrapped.add(0, 123));
    }

    /**
     * IndexOutOfBoundsException with Integer.MIN_VALUE index **
     */
    @Test
    void add_IndexMinValue_ThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> standaloneList.add(Integer.MIN_VALUE, 0));
    }

    /**
     * NullPointerException when internal list reference is null **
     */
    @Test
    void add_NullBackingList_ThrowsNullPointerException() throws Exception {
        // Use reflection to invoke the constructor that accepts a List and pass null.
        // The constructor is public (as used in other tests), so we can call it directly.
        ConcurrentList<Integer> broken = new ConcurrentList<>((List<Integer>) null);
        // The internal 'list' field is now null; any add should NPE.
        assertThrows(NullPointerException.class, () -> broken.add(0, 1));
    }
}