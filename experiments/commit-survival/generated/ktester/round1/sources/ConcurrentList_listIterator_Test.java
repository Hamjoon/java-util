import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
// <-- added import for the class under test
import com.cedarsoftware.util.ConcurrentList;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_listIterator_Test {

    private ConcurrentList<Integer> concurrentList;

    /**
     * A deliberately broken List implementation used in a couple of tests.
     * It throws IllegalStateException from its iterator/listIterator methods.
     */
    static class BadList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new IllegalStateException("bad iterator");
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public Iterator<E> iterator() {
            throw new IllegalStateException("bad iterator");
        }

        @Override
        public ListIterator<E> listIterator() {
            throw new IllegalStateException("bad iterator");
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            throw new IllegalStateException("bad iterator");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test to guarantee isolation.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(List.of(10, 20, 30, 40));
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        concurrentList = null;
    }

    @Test
    void listIteratorProvidesCorrectSnapshot() {
        // Obtain an iterator – it should reflect the current state.
        ListIterator<Integer> iterator = concurrentList.listIterator();
        // Verify the iterator traverses the expected elements.
        assertTrue(iterator.hasNext());
        assertEquals(10, iterator.next());
        assertEquals(20, iterator.next());
        // Modify the underlying list after the iterator has been created.
        concurrentList.add(50);
        concurrentList.remove(Integer.valueOf(10));
        // The iterator must continue to see the original snapshot (10,20,30,40)
        // and must not be affected by the later modifications.
        assertEquals(30, iterator.next());
        assertEquals(40, iterator.next());
        assertFalse(iterator.hasNext());
        // Verify the underlying list now contains the modifications.
        assertEquals(List.of(20, 30, 40, 50), new ArrayList<>(concurrentList));
    }

    @Test
    void listIteratorOnEmptyListHasNoElements() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        ListIterator<String> it = empty.listIterator();
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertThrows(IndexOutOfBoundsException.class, it::next);
        assertThrows(IndexOutOfBoundsException.class, it::previous);
    }

    @Test
    void iteratorRemoveDoesNotAffectUnderlyingList() {
        ListIterator<Integer> iterator = concurrentList.listIterator();
        // Advance to first element and remove it via the iterator.
        assertEquals(10, iterator.next());
        // removes from the snapshot copy, not the real list
        iterator.remove();
        // The underlying ConcurrentList must remain unchanged.
        assertEquals(List.of(10, 20, 30, 40), new ArrayList<>(concurrentList));
        // The iterator should now be positioned correctly within its own copy.
        assertEquals(20, iterator.next());
    }

    @Test
    void iteratorSetUpdatesSnapshotOnly() {
        ListIterator<Integer> iterator = concurrentList.listIterator();
        // Move to second element and replace it.
        // 10
        iterator.next();
        // 20
        iterator.next();
        iterator.set(99);
        // Underlying list stays the same.
        assertEquals(List.of(10, 20, 30, 40), new ArrayList<>(concurrentList));
        // Verify snapshot reflects the change.
        assertEquals(99, iterator.previous());
    }

    @Test
    void listIteratorSupportsBidirectionalTraversal() {
        ListIterator<Integer> iterator = concurrentList.listIterator();
        // Forward traversal
        assertTrue(iterator.hasNext());
        assertEquals(10, iterator.next());
        assertEquals(20, iterator.next());
        // Backward traversal
        assertTrue(iterator.hasPrevious());
        assertEquals(20, iterator.previous());
        assertEquals(10, iterator.previous());
        // At the start now
        assertFalse(iterator.hasPrevious());
        assertThrows(IndexOutOfBoundsException.class, iterator::previous);
    }

    /* ---------- Empty list iterator – hasPrevious/hasNext ---------- */
    @Test
    void emptyListIteratorHasNoPreviousOrNext() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        ListIterator<String> it = empty.listIterator();
        assertFalse(it.hasNext(), "Empty iterator must report no next element");
        assertFalse(it.hasPrevious(), "Empty iterator must report no previous element");
        assertThrows(IndexOutOfBoundsException.class, it::next, "next() on empty iterator should throw");
        assertThrows(IndexOutOfBoundsException.class, it::previous, "previous() on empty iterator should throw");
    }

    /* ---------- Forward traversal – element order & index tracking ---------- */
    @Test
    void forwardTraversalReturnsElementsInInsertionOrder() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("A", "B", "C"));
        ListIterator<String> it = list.listIterator();
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertTrue(it.hasNext());
        assertEquals("A", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertEquals("B", it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertEquals("C", it.next());
        assertEquals(3, it.nextIndex());
        assertEquals(2, it.previousIndex());
        assertFalse(it.hasNext());
    }

    /* ---------- Backward traversal after reaching the end ---------- */
    @Test
    void backwardTraversalAfterFullForwardPass() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("X", "Y", "Z"));
        ListIterator<String> it = list.listIterator();
        // Move to the end
        while (it.hasNext()) it.next();
        // Now traverse backwards
        assertTrue(it.hasPrevious());
        assertEquals("Z", it.previous());
        assertEquals(2, it.nextIndex());
        assertEquals(1, it.previousIndex());
        assertEquals("Y", it.previous());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        assertEquals("X", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertFalse(it.hasPrevious());
    }

    /* ---------- Iterator independence from modifications ---------- */
    @Test
    void iteratorIsIndependentFromSubsequentListModifications() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2));
        ListIterator<Integer> it = list.listIterator();
        // Mutate the underlying list
        list.add(3);
        list.remove(Integer.valueOf(1));
        // Iterator must still see the original snapshot (1,2)
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorRemoveThrowsIllegalStateWhenCalledWithoutNext() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2));
        ListIterator<Integer> it = list.listIterator();
        // According to ListIterator contract, remove() without a preceding next()/previous()
        // should throw IllegalStateException.
        assertThrows(IllegalStateException.class, it::remove);
    }

    /* ---------- Snapshot mutability (remove, add, set) ---------- */
    @Test
    void iteratorRemoveAffectsOnlySnapshot() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("X", "Y", "Z"));
        ListIterator<String> it = list.listIterator();
        assertEquals("X", it.next());
        // remove from snapshot only
        it.remove();
        // Snapshot no longer contains "X"
        assertEquals("Y", it.next());
        // Underlying list unchanged
        assertEquals(List.of("X", "Y", "Z"), new ArrayList<>(list));
    }

    @Test
    void iteratorAddAffectsOnlySnapshot() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2));
        ListIterator<Integer> it = list.listIterator();
        // cursor after first element
        assertEquals(1, it.next());
        // insert into snapshot
        it.add(99);
        // The newly added element should be returned by next()
        assertEquals(99, it.next());
        assertEquals(2, it.next());
        // Original list unchanged
        assertEquals(List.of(1, 2), new ArrayList<>(list));
    }

    @Test
    void iteratorSetAffectsOnlySnapshot() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("a", "b"));
        ListIterator<String> it = list.listIterator();
        assertEquals("a", it.next());
        it.set("alpha");
        // Snapshot now yields "alpha" then "b"
        assertEquals("alpha", it.previous());
        assertEquals("b", it.next());
        // Underlying list unchanged
        assertEquals(List.of("a", "b"), new ArrayList<>(list));
    }

    /* ---------- Null element handling ---------- */
    @Test
    void iteratorHandlesNullElementsCorrectly() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(null, "foo", null));
        ListIterator<String> it = list.listIterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertEquals(1, it.nextIndex());
        assertEquals("foo", it.next());
        assertEquals(2, it.nextIndex());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorRemoveOnNullElementAffectsOnlySnapshot() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(null, "foo"));
        ListIterator<String> it = list.listIterator();
        assertNull(it.next());
        // remove null from snapshot
        it.remove();
        assertEquals("foo", it.next());
        assertFalse(it.hasNext());
        // Original list still contains the null at index 0
        assertEquals(Arrays.asList(null, "foo"), new ArrayList<>(list));
    }

    /* ---------- Multiple independent iterators ---------- */
    @Test
    void multipleIteratorsMaintainIndependentState() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(10, 20, 30, 40));
        ListIterator<Integer> itA = list.listIterator();
        ListIterator<Integer> itB = list.listIterator();
        // Advance A two steps
        assertEquals(10, itA.next());
        assertEquals(20, itA.next());
        // Advance B one step
        assertEquals(10, itB.next());
        // Next on A should be 30, on B should be 20
        assertEquals(30, itA.next());
        assertEquals(20, itB.next());
    }

    @Test
    void iteratorMutationsDoNotAffectOtherIteratorsOrUnderlyingList() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2, 3));
        ListIterator<Integer> itA = list.listIterator();
        ListIterator<Integer> itB = list.listIterator();
        // A removes first element from its snapshot
        assertEquals(1, itA.next());
        itA.remove();
        // B should still see the original first element
        assertEquals(1, itB.next());
        // Underlying list unchanged
        assertEquals(List.of(1, 2, 3), new ArrayList<>(list));
    }

    /* ---------- Large list boundary traversal ---------- */
    @Test
    void largeListIteratorForwardAndBackwardIndexes() {
        int size = 10000;
        List<Integer> data = new ArrayList<>(size);
        for (int i = 0; i < size; i++) data.add(i);
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(data);
        ListIterator<Integer> it = list.listIterator();
        int expectedIndex = 0;
        while (it.hasNext()) {
            assertEquals(expectedIndex, it.nextIndex(), "nextIndex before next()");
            assertEquals(expectedIndex - 1, it.previousIndex(), "previousIndex before next()");
            assertEquals(expectedIndex, it.next());
            expectedIndex++;
        }
        assertEquals(size, it.nextIndex());
        assertEquals(size - 1, it.previousIndex());
        // Backward traversal
        while (it.hasPrevious()) {
            expectedIndex--;
            assertEquals(expectedIndex, it.previousIndex(), "previousIndex before previous()");
            assertEquals(expectedIndex - 1, it.nextIndex(), "nextIndex before previous()");
            assertEquals(expectedIndex - 1, it.previous());
        }
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
    }

    /* ---------- Read‑write lock behavior (using reflection & Mockito) ---------- */
    @Test
    void listIteratorTriggersReadLockAcquireAndRelease() throws Exception {
        // Spy on the internal lock to verify lock interactions
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2));
        // Obtain the private ReadWriteLock field via reflection
        Field lockField = ConcurrentList.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReadWriteLock mockLock = mock(ReadWriteLock.class);
        Lock mockReadLock = mock(Lock.class);
        when(mockLock.readLock()).thenReturn(mockReadLock);
        lockField.set(list, mockLock);
        // Call listIterator – this should invoke readOperation which uses the lock
        ListIterator<Integer> it = list.listIterator();
        // Verify lock acquisition and release order
        InOrder inOrder = inOrder(mockReadLock);
        inOrder.verify(mockReadLock).lock();
        inOrder.verify(mockReadLock).unlock();
        // Ensure the iterator works as expected
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void listIteratorPropagatesExceptionFromLockAcquisition() throws Exception {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2));
        // Replace the lock with a mock that throws on lock()
        Field lockField = ConcurrentList.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReadWriteLock mockLock = mock(ReadWriteLock.class);
        Lock mockReadLock = mock(Lock.class);
        doThrow(new RuntimeException("lock failure")).when(mockReadLock).lock();
        when(mockLock.readLock()).thenReturn(mockReadLock);
        lockField.set(list, mockLock);
        RuntimeException ex = assertThrows(RuntimeException.class, list::listIterator);
        assertEquals("lock failure", ex.getMessage());
    }

    /* ---------- Exception scenarios ---------- */
    @Test
    void listIteratorThrowsWhenBackingListIsNull() throws Exception {
        // Create an instance via the default constructor and then nullify the internal list.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(list, null);
        assertThrows(NullPointerException.class, list::listIterator);
    }

    @Test
    void listIteratorPropagatesExceptionFromBackingListIterator() throws Exception {
        // Use the BadList defined above – its iterator() throws IllegalStateException
        ConcurrentList<Integer> clist = new ConcurrentList<>();
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(clist, new BadList<>());
        IllegalStateException ex = assertThrows(IllegalStateException.class, clist::listIterator);
        assertEquals("bad iterator", ex.getMessage());
    }

    /* ---------- Concurrent iterator creation ---------- */
    @Test
    void concurrentCallsToListIteratorYieldIndependentSnapshots() throws Exception {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("a", "b", "c"));
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<List<String>>> futures = new ArrayList<>();
        Callable<List<String>> task = () -> {
            ListIterator<String> it = list.listIterator();
            List<String> collected = new ArrayList<>();
            while (it.hasNext()) collected.add(it.next());
            return collected;
        };
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(task));
        }
        for (Future<List<String>> f : futures) {
            assertEquals(List.of("a", "b", "c"), f.get());
        }
        exec.shutdownNow();
    }

    @Test
    void iteratorCreatedBeforeConcurrentModificationKeepsOriginalSnapshot() throws Exception {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(List.of(1, 2));
        // Thread 1 obtains iterator
        ListIterator<Integer> it = list.listIterator();
        // Thread 2 modifies the underlying list
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<?> modFuture = exec.submit(() -> list.add(3));
        // ensure modification completed
        modFuture.get();
        exec.shutdownNow();
        // Iterator from Thread 1 must still see only the original elements
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertFalse(it.hasNext());
    }
}
