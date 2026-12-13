import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReadWriteLock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_add_Test {

    /**
     * The list instance used in most tests.
     */
//     private ConcurrentList<Integer> list;

    /**
     * A backing list used to test the constructor that wraps an existing list.
     */
    private List<Integer> backingList;

    /**
     * Simple flaky list that throws on the first {@code add} call.
     */
    static class LocalFlakyList<E> implements List<E> {

        private final List<E> delegate = new ArrayList<>();

        private boolean first = true;

        @Override
        public boolean add(E e) {
            if (first) {
                first = false;
                throw new RuntimeException("first failure");
            }
            return delegate.add(e);
        }

        // Minimal delegation for the rest of List API
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return delegate.addAll(index, c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public E set(int index, E element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, E element) {
            delegate.add(index, element);
        }

        @Override
        public E remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public int indexOf(Object o) {
            return delegate.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return delegate.lastIndexOf(o);
        }

        @Override
        public ListIterator<E> listIterator() {
            return delegate.listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return delegate.listIterator(index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return delegate.subList(fromIndex, toIndex);
        }
    }

    /**
     * Another flaky list used in a few tests.
     */
    static class FlakyList<E> implements List<E> {

        private final List<E> delegate = new ArrayList<>();

        private boolean first = true;

        @Override
        public boolean add(E e) {
            if (first) {
                first = false;
                throw new RuntimeException("first failure");
            }
            return delegate.add(e);
        }

        // Delegation (same as above)
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return delegate.addAll(index, c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public E set(int index, E element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, E element) {
            delegate.add(index, element);
        }

        @Override
        public E remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public int indexOf(Object o) {
            return delegate.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return delegate.lastIndexOf(o);
        }

        @Override
        public ListIterator<E> listIterator() {
            return delegate.listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return delegate.listIterator(index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return delegate.subList(fromIndex, toIndex);
        }
    }

    // --- delegate the remaining methods -------------------------------------------------
    @BeforeEach
    void setupBeforeEach() {
//         list = new ConcurrentList<>();
        backingList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        list = null;
        backingList = null;
    }

    @Test
    void addSingleElement_returnsTrueAndIncreasesSize() {
        assertTrue(list.isEmpty(), "Pre‑condition: list should start empty");
        boolean result = list.add(42);
        assertTrue(result, "add(E) should return true when the element is added");
        assertEquals(1, list.size(), "Size should be 1 after adding one element");
        assertEquals(42, list.get(0), "The stored element should be the one that was added");
    }

    @Test
    void addNullElement_isAllowedAndStored() {
        assertTrue(list.isEmpty());
        boolean result = list.add(null);
        assertTrue(result, "add(null) should return true");
        assertEquals(1, list.size(), "Size should be 1 after adding null");
        assertNull(list.get(0), "The element at index 0 should be null");
    }

    @Test
    void addMultipleElementsConcurrently_resultsInCorrectSizeAndContents() throws InterruptedException {
        int numberOfAdds = 10000;
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        for (int i = 0; i < numberOfAdds; i++) {
            final int value = i;
            executor.submit(() -> list.add(value));
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(2, TimeUnit.MINUTES), "Executor should finish within the timeout");
        assertEquals(numberOfAdds, list.size(), "Size must match the number of successful add operations");
        for (int i = 0; i < numberOfAdds; i++) {
            assertTrue(list.contains(i), "List should contain element " + i);
        }
    }

//     @Test
//     void addWithWrappedBackingList_reflectsInBothLists() {
//         ConcurrentList<Integer> wrapped = new ConcurrentList<>(backingList);
//         assertTrue(backingList.isEmpty(), "Backing list should start empty");
//         assertTrue(wrapped.isEmpty(), "Wrapped list should start empty");
//         wrapped.add(7);
//         wrapped.add(13);
//         assertEquals(2, wrapped.size(), "Wrapped list should have two elements");
//         assertEquals(2, backingList.size(), "Backing list should also have two elements");
//         assertEquals(List.of(7, 13), wrapped, "Wrapped list contents should match the added values");
//         assertEquals(List.of(7, 13), backingList, "Backing list should contain the same values");
//     }

//     @Test
//     void addReturnsFalseWhenUnderlyingListRejects() {
//         List<Integer> fixed = new ArrayList<>(List.of(1, 2));
//         List<Integer> unmodifiable = Collections.unmodifiableList(fixed);
//         ConcurrentList<Integer> unmodList = new ConcurrentList<>(unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> unmodList.add(3));
//     }

    @ParameterizedTest(name = "{index}: add({0})")
    @CsvSource({ "'firstElement', true", "null, true", "'duplicate', true" })
    void addBasicSuccessfulAdditions(String element, boolean expectedResult) {
        assertTrue(list.isEmpty(), "Pre‑condition: list should start empty");
        Integer value = element == null ? null : element.hashCode();
        boolean result = list.add(value);
        assertEquals(expectedResult, result);
        assertEquals(1, list.size());
        if (element != null) {
            assertEquals(element.hashCode(), list.get(0));
        } else {
            assertNull(list.get(0));
        }
    }

//     @Test
//     void addUnderlyingListReturnsFalse() {
//         @SuppressWarnings("unchecked")
//         List<String> mockList = mock(List.class);
//         when(mockList.add(anyString())).thenReturn(false);
//         ConcurrentList<String> cl = new ConcurrentList<>(mockList);
//         boolean result = cl.add("ignored");
//         assertFalse(result, "add should propagate false from the underlying list");
//         verify(mockList, times(1)).add("ignored");
//     }

//     @Test
//     void addUnderlyingListThrowsRuntimeException() {
//         @SuppressWarnings("unchecked")
//         List<String> mockList = mock(List.class);
//         when(mockList.add(anyString())).thenThrow(new RuntimeException("boom"));
//         ConcurrentList<String> cl = new ConcurrentList<>(mockList);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cl.add("triggerException"));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void addWhileReadLockHeld() throws Exception {
//         Field lockField = ConcurrentList.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         ReadWriteLock lock = (ReadWriteLock) lockField.get(list);
//         CountDownLatch readLockAcquired = new CountDownLatch(1);
//         CountDownLatch releaseReadLock = new CountDownLatch(1);
//         Thread reader = new Thread(() -> {
//             lock.readLock().lock();
//             try {
//                 readLockAcquired.countDown();
//                 releaseReadLock.await();
//             } catch (InterruptedException ignored) {
//             } finally {
//                 lock.readLock().unlock();
//             }
//         });
//         reader.start();
//         assertTrue(readLockAcquired.await(1, TimeUnit.SECONDS), "Read lock should be acquired");
//         boolean result = list.add(99);
//         assertTrue(result);
//         assertEquals(1, list.size());
//         assertEquals(99, list.get(0));
//         releaseReadLock.countDown();
//         reader.join();
//     }

    @Test
    void addAfterClear() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals(3, list.size());
        list.clear();
        assertTrue(list.isEmpty(), "List should be empty after clear");
        boolean result = list.add(42);
        assertTrue(result);
        assertEquals(1, list.size());
        assertEquals(42, list.get(0));
    }

    @Test
    void addAfterRemove() {
        list.add(10);
        assertTrue(list.remove(Integer.valueOf(10)));
        assertTrue(list.isEmpty());
        boolean result = list.add(20);
        assertTrue(result);
        assertEquals(1, list.size());
        assertEquals(20, list.get(0));
    }

//     @Test
//     void addBlocksWhenWriteLockHeld() throws Exception {
//         Field lockField = ConcurrentList.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         ReadWriteLock lock = (ReadWriteLock) lockField.get(list);
//         CountDownLatch lockHeld = new CountDownLatch(1);
//         CountDownLatch releaseLock = new CountDownLatch(1);
//         Thread holder = new Thread(() -> {
//             lock.writeLock().lock();
//             try {
//                 lockHeld.countDown();
//                 releaseLock.await();
//             } catch (InterruptedException ignored) {
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         });
//         holder.start();
//         assertTrue(lockHeld.await(1, TimeUnit.SECONDS), "Write lock should be held by helper thread");
//         ExecutorService exec = Executors.newSingleThreadExecutor();
//         Future<Boolean> future = exec.submit(() -> list.add(123));
//         Thread.sleep(100);
//         assertFalse(future.isDone(), "add should be blocked while write lock is held");
//         releaseLock.countDown();
//         boolean added = future.get(2, TimeUnit.SECONDS);
//         assertTrue(added);
//         assertEquals(1, list.size());
//         assertEquals(123, list.get(0));
//         exec.shutdownNow();
//         holder.join();
//     }

//     @Test
//     void addUnderlyingListThrowsUnsupportedOperationException() {
//         List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>(List.of(1, 2)));
//         ConcurrentList<Integer> cl = new ConcurrentList<>(unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> cl.add(3));
//     }

//     @Test
//     void lockReleasedAfterExceptionAndSubsequentAddSucceeds() throws Exception {
//         ConcurrentList<Integer> cl = new ConcurrentList<>(new LocalFlakyList<>());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cl.add(1));
//         assertEquals("first failure", ex.getMessage());
//         assertTrue(cl.add(2));
//         assertEquals(1, cl.size());
//         assertEquals(2, cl.get(0));
//     }

//     @Test
//     void addUnderlyingListThrowsClassCastException() {
//         @SuppressWarnings("unchecked")
//         List<Integer> mock = mock(List.class);
//         when(mock.add(any())).thenThrow(new ClassCastException("bad type"));
//         ConcurrentList<Integer> cl = new ConcurrentList<>(mock);
//         assertThrows(ClassCastException.class, () -> cl.add(10));
//     }

//     @Test
//     void addUnderlyingListThrowsIllegalArgumentException() {
//         @SuppressWarnings("unchecked")
//         List<String> mock = mock(List.class);
//         when(mock.add(eq("illegal"))).thenThrow(new IllegalArgumentException("illegal value"));
//         when(mock.add(argThat(s -> !"illegal".equals(s)))).thenReturn(true);
//         ConcurrentList<String> cl = new ConcurrentList<>(mock);
//         assertThrows(IllegalArgumentException.class, () -> cl.add("illegal"));
//         assertTrue(cl.add("ok"));
//     }

//     @Test
//     void addUnderlyingListThrowsNullPointerException() {
//         @SuppressWarnings("unchecked")
//         List<Integer> mock = mock(List.class);
//         when(mock.add(isNull())).thenThrow(new NullPointerException("null not allowed"));
//         ConcurrentList<Integer> cl = new ConcurrentList<>(mock);
//         assertThrows(NullPointerException.class, () -> cl.add(null));
//     }

//     @Test
//     void addUnderlyingListThrowsIllegalStateException() {
//         @SuppressWarnings("unchecked")
//         List<Integer> mock = mock(List.class);
//         when(mock.add(anyInt())).thenThrow(new IllegalStateException("frozen"));
//         ConcurrentList<Integer> cl = new ConcurrentList<>(mock);
//         assertThrows(IllegalStateException.class, () -> cl.add(5));
//     }
}