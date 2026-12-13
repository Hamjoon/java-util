package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toArray_Test {

    /**
     * List used in the tests – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (stand‑alone mode) for most tests.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to help the garbage collector; not strictly necessary.
        list.clear();
    }

    private static Stream<Arguments> simpleScenarios() {
        return Stream.of(Arguments.of(Collections.emptyList(), new Object[] {}), Arguments.of(Collections.singletonList("alpha".hashCode()), new Object[] { "alpha".hashCode() }), Arguments.of(Arrays.asList(1, 2, 3), new Object[] { 1, 2, 3 }));
    }

    @Test
    void testToArrayOnEmptyList() {
        // GIVEN an empty ConcurrentList
        assertTrue(list.isEmpty(), "Precondition: list should be empty");
        // WHEN toArray() is invoked
        Object[] array = list.toArray();
        // THEN the result is an empty array
        assertNotNull(array, "Returned array must not be null");
        assertEquals(0, array.length, "Array length should be 0 for an empty list");
    }

    @Test
    void testToArrayWithElements() {
        // GIVEN a list with several elements
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size(), "Precondition: list should contain three elements");
        // WHEN toArray() is called
        Object[] array = list.toArray();
        // THEN the array contains the same elements in the same order
        assertArrayEquals(new Object[] { 10, 20, 30 }, array, "Array contents must match the list order");
    }

    @Test
    void testToArraySnapshotBehaviour() {
        // GIVEN a populated list
        list.add(1);
        list.add(2);
        list.add(3);
        // WHEN toArray() is called
        Object[] snapshot = list.toArray();
        // AND the list is mutated after the snapshot
        list.add(4);
        list.remove(Integer.valueOf(2));
        // THEN the previously obtained array remains unchanged
        assertArrayEquals(new Object[] { 1, 2, 3 }, snapshot, "Array returned by toArray() must represent a snapshot at call time");
    }

    @Test
    void testToArrayWithWrappedList() {
        // GIVEN an existing mutable list
        List<Integer> backing = new ArrayList<>();
        backing.add(100);
        backing.add(200);
        backing.add(300);
        // AND a ConcurrentList that wraps it
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // WHEN toArray() is invoked on the wrapper
        Object[] result = wrapped.toArray();
        // THEN the result reflects the backing list's current state
        assertArrayEquals(new Object[] { 100, 200, 300 }, result, "Wrapped list should expose the same elements via toArray()");
    }

    @Test
    void testToArrayWithNullElements() {
        // GIVEN a list that permits null (ArrayList does)
        list.add(null);
        list.add(42);
        // WHEN toArray() is called
        Object[] array = list.toArray();
        // THEN the array contains the null element in the correct position
        assertArrayEquals(new Object[] { null, 42 }, array, "Array must preserve null elements");
    }

    @Test
    void testToArraySingleElement() {
        // GIVEN a list with a single element
        // store as Integer to keep list type
        list.add("alpha".hashCode());
        assertEquals(1, list.size());
        // WHEN toArray() is called
        Object[] array = list.toArray();
        // THEN the array contains exactly that element
        assertArrayEquals(new Object[] { "alpha".hashCode() }, array);
    }

    @Test
    void testToArrayMultipleElementsOrderPreserved() {
        // GIVEN a list with several integers
        list.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, list.size());
        // WHEN toArray() is called
        Object[] array = list.toArray();
        // THEN order is preserved
        assertArrayEquals(new Object[] { 1, 2, 3 }, array);
    }

    @Test
    void testToArrayDistinctInstancesOnSuccessiveCalls() {
        // GIVEN a populated list
        list.addAll(Arrays.asList(5, 6, 7));
        // WHEN toArray() is called twice
        Object[] first = list.toArray();
        Object[] second = list.toArray();
        // THEN the two arrays are equal in content but not the same reference
        assertArrayEquals(first, second);
        assertNotSame(first, second, "Each call must return a new array instance");
    }

    @Test
    void testToArrayAfterClearReturnsEmptyArray() {
        // GIVEN a list with elements then cleared
        list.addAll(Arrays.asList(1, 2, 3));
        list.clear();
        assertTrue(list.isEmpty());
        // WHEN toArray() is called
        Object[] array = list.toArray();
        // THEN an empty array is returned
        assertNotNull(array);
        assertEquals(0, array.length);
    }

    @Test
    void testToArrayDuplicateElementsPreserved() {
        // GIVEN a list containing duplicates
        List<String> backing = new ArrayList<>(Arrays.asList("x", "x", "y", "x"));
        ConcurrentList<String> dupList = new ConcurrentList<>(backing);
        // WHEN toArray() is called
        Object[] array = dupList.toArray();
        // THEN duplicates are kept and order is unchanged
        assertArrayEquals(new Object[] { "x", "x", "y", "x" }, array);
    }

    @Test
    void testToArrayLargeSizeBoundary() {
        // GIVEN a large list (10,000 integers)
        int size = 10_000;
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        assertEquals(size, list.size());
        // WHEN toArray() is called
        Object[] array = list.toArray();
        // THEN the array length matches and contains the correct sequence
        assertEquals(size, array.length);
        for (int i = 0; i < size; i++) {
            assertEquals(i, array[i]);
        }
    }

    @Test
    void testToArrayConcurrentSnapshotEqualityAndIndependence() throws Exception {
        // GIVEN a list that will be populated concurrently
        final int ELEMENTS = 1000;
        for (int i = 0; i < ELEMENTS; i++) {
            list.add(i);
        }
        // Latches to synchronize start of the two reader threads
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(3);
        Callable<Object[]> reader = () -> {
            // signal ready
            ready.countDown();
            // wait for the go signal
            start.await();
            // snapshot
            return list.toArray();
        };
        // A writer that adds more elements while readers are waiting
        Runnable writer = () -> {
            try {
                // Ensure both readers are ready before we modify
                ready.await();
                // Slight delay to increase chance of interleaving
                Thread.sleep(10);
                for (int i = ELEMENTS; i < ELEMENTS + 100; i++) {
                    list.add(i);
                }
            } catch (InterruptedException ignored) {
            }
        };
        Future<Object[]> f1 = exec.submit(reader);
        Future<Object[]> f2 = exec.submit(reader);
        exec.submit(writer);
        // Release readers simultaneously
        start.countDown();
        Object[] arr1 = f1.get(2, TimeUnit.SECONDS);
        Object[] arr2 = f2.get(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        // THEN both snapshots have identical content (the state before writer added)
        assertArrayEquals(arr1, arr2, "Concurrent snapshots must be equal in content");
        // AND they are distinct objects
        assertNotSame(arr1, arr2, "Each snapshot must be a separate array instance");
    }

    @Test
    void testToArrayDoesNotReflectLaterConcurrentModification() throws Exception {
        // GIVEN a list with initial elements
        list.addAll(Arrays.asList(1, 2, 3));
        // Use a latch to capture the moment after toArray() returns
        CountDownLatch afterRead = new CountDownLatch(1);
        ExecutorService exec = Executors.newSingleThreadExecutor();
        // Reader thread that captures snapshot then signals
        Future<Object[]> snapshotFuture = exec.submit(() -> {
            Object[] snapshot = list.toArray();
            // signal that snapshot is taken
            afterRead.countDown();
            return snapshot;
        });
        // Wait for snapshot to be taken
        assertTrue(afterRead.await(1, TimeUnit.SECONDS));
        // Mutate the list after snapshot
        list.addAll(Arrays.asList(4, 5));
        // Retrieve snapshot
        Object[] snapshot = snapshotFuture.get(1, TimeUnit.SECONDS);
        exec.shutdownNow();
        // THEN snapshot must not contain the newly added elements
        assertArrayEquals(new Object[] { 1, 2, 3 }, snapshot);
    }

    @Test
    void testToArrayThrowsWhenInternalListIsNull() throws Exception {
        // Construct a ConcurrentList with a valid backing list first
        ConcurrentList<Integer> faulty = new ConcurrentList<>(new ArrayList<>());
        // Use reflection to set the private 'list' field to null
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(faulty, null);
        // WHEN toArray() is invoked, a NullPointerException should be thrown
        assertThrows(NullPointerException.class, faulty::toArray, "Calling toArray() with a null internal list must throw NPE");
    }

    @Test
    void testToArrayPropagatesExceptionFromUnderlyingList() {
        // Mock a List that throws IllegalStateException from toArray()
        @SuppressWarnings("unchecked")
        List<Integer> mockList = mock(List.class);
        when(mockList.toArray()).thenThrow(new IllegalStateException("boom"));
        // Wrap the mock with ConcurrentList
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(mockList);
        // THEN the exception should propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, wrapper::toArray);
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest(name = "toArray on list {0}")
    @MethodSource("simpleScenarios")
    void testToArrayParameterized(List<Integer> initial, Object[] expected) {
        // GIVEN a fresh ConcurrentList populated with the supplied data
        ConcurrentList<Integer> paramList = new ConcurrentList<>();
        paramList.addAll(initial);
        // WHEN toArray() is called
        Object[] result = paramList.toArray();
        // THEN the result matches the expected array
        assertArrayEquals(expected, result);
    }
}