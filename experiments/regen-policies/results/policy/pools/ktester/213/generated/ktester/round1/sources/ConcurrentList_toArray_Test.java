package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import static org.mockito.Mockito.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toArray_Test {

    /**
     * List under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * Backing list used for wrapper‑mode tests.
     */
    private List<Integer> backingList;

    /**
     * A List implementation whose {@code toArray()} always throws a RuntimeException.
     */
    private static class ThrowingList<E> implements List<E> {

        @Override
        public Object[] toArray() {
            throw new RuntimeException("boom");
        }

        // Minimal stub implementations – only methods required for compilation.
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray(Object[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }

        @Override
        public E get(int index) {
            return null;
        }

        @Override
        public E set(int index, E element) {
            return null;
        }

        @Override
        public void add(int index, E element) {
        }

        @Override
        public E remove(int index) {
            return null;
        }

        @Override
        public int indexOf(Object o) {
            return -1;
        }

        @Override
        public int lastIndexOf(Object o) {
            return -1;
        }

        @Override
        public ListIterator<E> listIterator() {
            return Collections.emptyListIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return Collections.emptyListIterator();
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return Collections.emptyList();
        }
    }

    /**
     * A List implementation that always returns a pre‑allocated static array from {@code toArray()}.
     */
    private static class FixedArrayList<E> implements List<E> {

        static final Object[] PRE_ALLOCATED = new Object[0];

        private final List<E> internal = new ArrayList<>();

        @Override
        public Object[] toArray() {
            // Return the static array regardless of contents.
            return PRE_ALLOCATED;
        }

        // Minimal stub implementations – only methods required for the test scenario.
        @Override
        public boolean add(E e) {
            return internal.add(e);
        }

        @Override
        public int size() {
            return internal.size();
        }

        @Override
        public boolean isEmpty() {
            return internal.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return internal.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return internal.iterator();
        }

        @Override
        public Object[] toArray(Object[] a) {
            return internal.toArray(a);
        }

        @Override
        public boolean remove(Object o) {
            return internal.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return internal.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return internal.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return internal.addAll(index, c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return internal.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return internal.retainAll(c);
        }

        @Override
        public void clear() {
            internal.clear();
        }

        @Override
        public E get(int index) {
            return internal.get(index);
        }

        @Override
        public E set(int index, E element) {
            return internal.set(index, element);
        }

        @Override
        public void add(int index, E element) {
            internal.add(index, element);
        }

        @Override
        public E remove(int index) {
            return internal.remove(index);
        }

        @Override
        public int indexOf(Object o) {
            return internal.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return internal.lastIndexOf(o);
        }

        @Override
        public ListIterator<E> listIterator() {
            return internal.listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return internal.listIterator(index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return internal.subList(fromIndex, toIndex);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone mode
        list = new ConcurrentList<>();
        // Wrapper mode – initialise but do not use unless a test needs it.
        backingList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        list = null;
        backingList = null;
    }

    @Test
    void testToArrayOnEmptyList() {
        // Given: a freshly created empty ConcurrentList
        assertTrue(list.isEmpty(), "Precondition – list should be empty");
        // When
        Object[] result = list.toArray();
        // Then
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(0, result.length, "Array length should be 0 for an empty list");
    }

    @Test
    void testToArrayWithElements() {
        // Given
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size(), "Precondition – list should contain three elements");
        // When
        Object[] result = list.toArray();
        // Then
        assertArrayEquals(new Object[] { 10, 20, 30 }, result, "toArray should return an Object[] with the list's elements in order");
    }

    @Test
    void testToArrayPreservesNullElements() {
        // Given
        list.add(null);
        list.add(1);
        list.add(null);
        assertEquals(3, list.size(), "Precondition – list should contain three elements (including nulls)");
        // When
        Object[] result = list.toArray();
        // Then
        assertArrayEquals(new Object[] { null, 1, null }, result, "toArray must preserve null values and order");
    }

    @Test
    void testToArrayWrapperMode() {
        // Given: an existing mutable list that we wrap
        backingList.add(100);
        backingList.add(200);
        backingList.add(300);
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backingList);
        // When
        Object[] result = wrapped.toArray();
        // Then
        assertArrayEquals(new Object[] { 100, 200, 300 }, result, "toArray on a wrapped list should reflect the underlying list's contents");
    }

    @Test
    void testToArrayDuringConcurrentModifications() throws InterruptedException, ExecutionException {
        // Given: a list that will be populated concurrently
        int threadCount = 8;
        // total 1000 adds
        int perThreadAdds = 125;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Callable<Void> adder = () -> {
            for (int i = 0; i < perThreadAdds; i++) {
                list.add(i);
            }
            return null;
        };
        // When: start all adders and wait for completion
        List<Future<Void>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(adder));
        }
        for (Future<Void> f : futures) {
            // propagate any exception
            f.get();
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(1, TimeUnit.MINUTES), "Executor did not terminate in time");
        // Then: snapshot via toArray must contain exactly the number of elements added
        Object[] snapshot = list.toArray();
        assertEquals(threadCount * perThreadAdds, snapshot.length, "Snapshot array length should match total number of elements added");
        // Additional sanity: every element added appears at least once (duplicates are allowed)
        // because each thread adds the same range 0..124, we just verify that the array contains those values.
        for (int i = 0; i < perThreadAdds; i++) {
            boolean found = false;
            for (Object o : snapshot) {
                if (Integer.valueOf(i).equals(o)) {
                    found = true;
                    break;
                }
            }
            assertTrue(found, "Snapshot should contain value " + i);
        }
    }

    /**
     * 1. Empty list (wrapper mode) returns a fresh empty array.
     */
    @Test
    void testToArrayEmptyWrapperReturnsEmptyArray() {
        List<String> emptyBacking = new ArrayList<>();
        ConcurrentList<String> wrapped = new ConcurrentList<>(emptyBacking);
        Object[] arr = wrapped.toArray();
        assertNotNull(arr, "Array must not be null");
        assertEquals(0, arr.length, "Array length must be zero for an empty backing list");
    }

    /**
     * 2. Non‑empty list with Strings preserves insertion order.
     */
    @Test
    void testToArrayStringOrderPreserved() {
        ConcurrentList<String> strList = new ConcurrentList<>();
        strList.add("alpha");
        strList.add("beta");
        strList.add("gamma");
        Object[] arr = strList.toArray();
        assertArrayEquals(new Object[] { "alpha", "beta", "gamma" }, arr, "toArray must preserve insertion order for String elements");
    }

    /**
     * 3. Snapshot semantics – later modifications do not affect previously returned array.
     */
    @Test
    void testToArraySnapshotSemantics() {
        list.add(1);
        list.add(2);
        list.add(3);
        // capture snapshot
        Object[] snapshot = list.toArray();
        // modify the list after snapshot
        list.add(4);
        // snapshot must stay unchanged
        assertArrayEquals(new Object[] { 1, 2, 3 }, snapshot, "Snapshot array must not reflect modifications performed after toArray()");
        // also verify the live list now contains the new element
        assertEquals(4, list.size());
        assertEquals(4, list.get(3));
    }

    /**
     * 4. Each call returns a new array instance (no reuse).
     */
    @Test
    void testToArrayReturnsNewInstanceEachCall() {
        list.add(42);
        Object[] first = list.toArray();
        Object[] second = list.toArray();
        assertNotSame(first, second, "Each toArray() call must return a distinct array instance");
        assertArrayEquals(first, second, "Contents of both arrays must be identical");
    }

    /**
     * 5. Underlying list throws a RuntimeException – it propagates.
     */
    @Test
    void testToArrayPropagatesUnderlyingException() {
        List<Integer> throwing = new ThrowingList<>();
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(throwing);
        RuntimeException ex = assertThrows(RuntimeException.class, wrapped::toArray, "Exception from underlying list should propagate");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * 6. Verify that the read lock is acquired and released exactly once.
     */
    @Test
    void testReadLockAcquiredAndReleased() throws Exception {
        // Create a spy of ReentrantReadWriteLock and its read lock
        ReentrantReadWriteLock lockSpy = spy(new ReentrantReadWriteLock());
        ReentrantReadWriteLock.ReadLock readLockSpy = spy(lockSpy.readLock());
        // Force the lock field inside ConcurrentList to be our spy
        // The actual field name is assumed to be "lock" (private final ReadWriteLock lock;)
        Field lockField = ConcurrentList.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(list, lockSpy);
        // When
        // ensure list is not empty (to avoid any early returns)
        list.add(1);
        Object[] arr = list.toArray();
        // Then – verify lock usage
        verify(readLockSpy, times(1)).lock();
        verify(readLockSpy, times(1)).unlock();
        assertArrayEquals(new Object[] { 1 }, arr);
    }

    /**
     * 7. Duplicate elements are retained in order.
     */
    @Test
    void testToArrayRetainsDuplicatesInOrder() {
        ConcurrentList<String> dupList = new ConcurrentList<>();
        dupList.add("dup");
        dupList.add("dup");
        dupList.add("unique");
        Object[] arr = dupList.toArray();
        assertArrayEquals(new Object[] { "dup", "dup", "unique" }, arr, "Duplicates must appear in the same order as inserted");
    }

    /**
     * 8. After clear(), toArray() returns a fresh empty array.
     */
    @Test
    void testToArrayAfterClearReturnsEmptyArray() {
        list.add(5);
        list.add(6);
        list.clear();
        Object[] arr = list.toArray();
        assertNotNull(arr);
        assertEquals(0, arr.length, "Array must be empty after clear()");
    }

    /**
     * 9. Concurrent toArray calls produce consistent snapshots without deadlock.
     */
    @Test
    void testConcurrentToArrayCallsProduceConsistentSnapshots() throws InterruptedException, ExecutionException {
        // Populate list with known data
        IntStream.rangeClosed(1, 100).forEach(list::add);
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        Callable<Object[]> task = list::toArray;
        List<Future<Object[]>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(task));
        }
        // Collect results
        List<Object[]> results = new ArrayList<>();
        for (Future<Object[]> f : futures) {
            results.add(f.get());
        }
        exec.shutdown();
        assertTrue(exec.awaitTermination(1, TimeUnit.MINUTES), "Executor should terminate cleanly");
        // All arrays must have identical contents
        Object[] reference = results.get(0);
        for (Object[] arr : results) {
            assertArrayEquals(reference, arr, "All concurrent snapshots must have identical contents");
        }
    }

    /**
     * 10. Modifying the returned array does not affect the list.
     */
    @Test
    void testReturnedArrayIsIndependentFromList() {
        // Use a separate list of Strings to avoid type mismatch with the field 'list' (which is Integer‑typed)
        ConcurrentList<String> strList = new ConcurrentList<>();
        strList.add("first");
        strList.add("second");
        Object[] arr = strList.toArray();
        arr[0] = "changed";
        // List must still contain the original value
        assertEquals("first", strList.get(0), "List element must remain unchanged after mutating the returned array");
    }

    /**
     * 11. Underlying list returns a pre‑sized array – same reference is returned.
     */
    @Test
    void testToArrayReturnsSameReferenceWhenUnderlyingListProvidesIt() {
        FixedArrayList<String> custom = new FixedArrayList<>();
        custom.add("x");
        custom.add("y");
        ConcurrentList<String> wrapped = new ConcurrentList<>(custom);
        Object[] result = wrapped.toArray();
        assertSame(FixedArrayList.PRE_ALLOCATED, result, "ConcurrentList should return the exact array instance supplied by the backing list");
    }

    /**
     * 12. Constructor with null backing list – toArray() throws NPE.
     */
    @Test
    void testConstructorWithNullBackingListThrowsOnToArray() {
        ConcurrentList<Integer> nullWrapped = new ConcurrentList<>(null);
        assertThrows(NullPointerException.class, nullWrapped::toArray, "Calling toArray() on a ConcurrentList constructed with a null backing list must throw NPE");
    }
}
