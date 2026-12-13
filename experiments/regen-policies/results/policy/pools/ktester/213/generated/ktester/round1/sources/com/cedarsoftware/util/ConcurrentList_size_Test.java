import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.concurrent.locks.ReadWriteLock;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_size_Test {

    private List<Integer> list;

//     class FaultyConcurrentList<E> extends ConcurrentList<E> {

//         @Override
//         protected <T> T readOperation(Supplier<T> operation) {
//             throw new RuntimeException("Injected failure in readOperation");
//         }
    }

//     class FaultyConcurrentList<E> extends ConcurrentList<E> {

        @Override
        protected <T> T readOperation(Supplier<T> operation) {
            throw new RuntimeException("Injected failure in readOperation");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor for the majority of tests
//         list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary
        list = null;
    }

    @Test
    void sizeOnNewListIsZero() {
        assertEquals(0, list.size(), "A newly created ConcurrentList should have size 0");
        assertTrue(list.isEmpty(), "A newly created ConcurrentList should be empty");
    }

    @Test
    void sizeAfterAddingElements() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size(), "Size should reflect number of added elements");
    }

    @Test
    void sizeAfterRemovingElements() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals(3, list.size());
        list.remove(Integer.valueOf(2));
        assertEquals(2, list.size(), "Size should decrease after a successful removal");
        // remove element at index 0
        list.remove(0);
        assertEquals(1, list.size(), "Size should reflect remaining elements after another removal");
    }

//     @Test
//     void sizeWhenWrappingExistingList() {
//         List<Integer> backing = new ArrayList<>();
//         backing.add(100);
//         backing.add(200);
//         backing.add(300);
//         List<Integer> wrapped = new ConcurrentList<>(backing);
//         assertEquals(3, wrapped.size(), "Wrapped list size should match backing list size");
//         // Mutate backing list and ensure size reflects change (wrapper does not copy)
//         backing.add(400);
//         assertEquals(4, wrapped.size(), "Wrapped list should reflect modifications to the backing list");
//     }

    @Test
    void sizeUnderConcurrentAdds() throws InterruptedException, ExecutionException {
        int threadCount = 8;
        // total 2000 adds
        int addsPerThread = 250;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            final int base = i * addsPerThread;
            tasks.add(() -> {
                for (int j = 0; j < addsPerThread; j++) {
                    list.add(base + j);
                }
                return null;
            });
        }
        // Submit all tasks and wait for completion
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> f : futures) {
            // propagate any exception
            f.get();
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(1, TimeUnit.MINUTES), "Executor did not terminate in time");
        int expectedSize = threadCount * addsPerThread;
        assertEquals(expectedSize, list.size(), "Size after concurrent adds should equal total number of added elements");
    }

//     @Test
//     void sizeReturnsCorrectCountForPopulatedList() {
//         // Create a backing list with five elements and wrap it
//         List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
//         List<Integer> concurrent = new ConcurrentList<>(backing);
//         assertEquals(5, concurrent.size(), "ConcurrentList backed by a list of five elements should report size 5");
//     }

//     @Test
//     void sizeReturnsZeroForEmptyList() {
//         List<Integer> emptyBacking = new ArrayList<>();
//         List<Integer> concurrent = new ConcurrentList<>(emptyBacking);
//         assertEquals(0, concurrent.size(), "ConcurrentList backed by an empty list should report size 0");
//     }

//     @Test
//     void sizeReflectsChangesAfterAddAndRemoveOperations_case1() {
//         // Start with an empty list, add three elements, then remove one by index
//         List<Integer> cl = new ConcurrentList<>();
//         cl.add(10);
//         cl.add(20);
//         cl.add(30);
//         assertEquals(3, cl.size(), "Size after adding three elements should be 3");
//         // remove element at index 1 (value 20)
//         cl.remove(1);
//         assertEquals(2, cl.size(), "Size after removing one element should be 2");
//     }

//     @Test
//     void sizeReflectsChangesAfterAddAndRemoveOperations_case2() {
//         // Start with two elements
//         List<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2)));
//         // Add element at index 1
//         cl.add(1, 99);
//         assertEquals(3, cl.size(), "Size after add(int, E) should be 3");
//         // Add a collection of two elements
//         cl.addAll(Arrays.asList(100, 101));
//         assertEquals(5, cl.size(), "Size after addAll(Collection) should be 5");
//         // Remove a collection of two elements
//         cl.removeAll(Arrays.asList(1, 99));
//         assertEquals(3, cl.size(), "Size after removeAll(Collection) should be 3");
//     }

//     @Test
//     void sizeAfterClearOperation() {
//         List<Integer> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList(7, 8, 9)));
//         assertEquals(3, cl.size(), "Pre‑condition: list should contain three elements");
//         cl.clear();
//         assertEquals(0, cl.size(), "Size after clear() should be 0");
//     }

//     @Test
//     void sizeThrowsNullPointerExceptionWhenUnderlyingListIsNull() throws Exception {
//         // Create a normal instance then forcibly nullify its private 'list' field via reflection
//         ConcurrentList<Integer> cl = new ConcurrentList<>();
//         Field listField = ConcurrentList.class.getDeclaredField("list");
//         listField.setAccessible(true);
//         listField.set(cl, null);
//         // Expect a NullPointerException when size() attempts to invoke list::size
//         assertThrows(NullPointerException.class, cl::size, "Calling size() on a ConcurrentList with a null backing list should throw NPE");
//     }

//     @Test
//     void sizePropagatesExceptionThrownByReadOperation() {
//         // Subclass that overrides the protected readOperation method to throw a RuntimeException
//         class FaultyConcurrentList<E> extends ConcurrentList<E> {
// 
//             @Override
//             protected <T> T readOperation(Supplier<T> operation) {
//                 throw new RuntimeException("Injected failure in readOperation");
//             }
//         }
//         FaultyConcurrentList<Integer> faulty = new FaultyConcurrentList<>();
//         // Normal add works (uses writeOperation)
//         faulty.add(1);
//         RuntimeException ex = assertThrows(RuntimeException.class, faulty::size, "size() should propagate RuntimeException thrown by readOperation");
//         assertEquals("Injected failure in readOperation", ex.getMessage());
//     }

//     @Test
//     void sizeThrowsIllegalStateExceptionWhenReadLockCannotBeAcquired() throws Exception {
//         // Create a list and obtain its internal ReadWriteLock via reflection
//         ConcurrentList<Integer> cl = new ConcurrentList<>();
//         Field lockField = ConcurrentList.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         ReadWriteLock rwLock = (ReadWriteLock) lockField.get(cl);
//         // Acquire the write lock and hold it, preventing read lock acquisition
//         rwLock.writeLock().lock();
//         try {
//             // The implementation of readOperation is expected to throw IllegalStateException
//             // when it cannot obtain the read lock (e.g., via tryLock failure)
//             assertThrows(IllegalStateException.class, cl::size, "size() should throw IllegalStateException when read lock cannot be obtained");
//         } finally {
//             // Ensure the lock is released for test cleanliness
//             rwLock.writeLock().unlock();
//         }
//     }
}