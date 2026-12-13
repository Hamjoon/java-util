package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_isEmpty_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * A thread‑pool used by the concurrency test.
     */
    private ExecutorService executor;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – starts with an empty backing list.
        list = new ConcurrentList<>();
        // Executor is created only for the concurrency test; lazily instantiated there.
        executor = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Shut down the executor if it was used.
        if (executor != null) {
            executor.shutdownNow();
        }
        list = null;
    }

    private static Stream<Arguments> basicScenarios() {
        return Stream.of(Arguments.of(new int[] {}, true, "newly created list"), Arguments.of(new int[] { 5 }, false, "after adding a single element"), Arguments.of(new int[] { 1, 2, 3 }, true, "after clear"));
    }

    @Test
    void isEmpty_initiallyTrue() {
        // given – a newly created ConcurrentList (handled in @BeforeEach)
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "A newly created list must be empty");
    }

    @Test
    void isEmpty_becomesFalseAfterAdd() {
        // given
        list.add(42);
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "List should not be empty after an element is added");
    }

    @Test
    void isEmpty_becomesTrueAfterClear() {
        // given
        list.add(1);
        list.add(2);
        list.clear();
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "List should be empty after clear() is called");
    }

    @Test
    void isEmpty_wrapsExistingEmptyList() {
        // given – wrap an explicit empty ArrayList
        List<Integer> backing = new ArrayList<>();
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // when
        boolean empty = wrapped.isEmpty();
        // then
        assertTrue(empty, "Wrapped empty list must report empty");
    }

    @Test
    void isEmpty_wrapsExistingNonEmptyList() {
        // given – wrap a pre‑populated list
        List<Integer> backing = new ArrayList<>();
        backing.add(7);
        backing.add(8);
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // when
        boolean empty = wrapped.isEmpty();
        // then
        assertFalse(empty, "Wrapped list containing elements must report not empty");
    }

    @Test
    void isEmpty_concurrentModifications() throws InterruptedException, ExecutionException {
        // given – a list that will be populated concurrently
        int totalAdds = 500;
        executor = Executors.newFixedThreadPool(5);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < totalAdds; i++) {
            final int value = i;
            tasks.add(() -> {
                list.add(value);
                return null;
            });
        }
        // when – execute all tasks and wait for completion
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> f : futures) {
            // propagate any exception
            f.get();
        }
        // then – after all adds the list must not be empty
        assertFalse(list.isEmpty(), "List should not be empty after concurrent adds");
        assertEquals(totalAdds, list.size(), "Size must match number of added elements");
    }

    @Test
    void isEmpty_nullWrappedListThrowsException() {
        // given – attempt to wrap a null list
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<Integer>(null));
        assertEquals("List cannot be null", ex.getMessage(), "Constructor should reject a null backing list");
    }

    /**
     * Null element handling – list should not be empty after adding null.
     */
    @Test
    void isEmpty_afterAddingNullElement() {
        list.add(null);
        assertFalse(list.isEmpty(), "List containing a null element must not be empty");
    }

    /**
     * Remove elements one‑by‑one using remove(int) and verify emptiness.
     */
    @Test
    void isEmpty_afterRemovingAllElementsIndividually() {
        list.add(10);
        list.add(20);
        list.add(30);
        // remove in reverse order to avoid index shift complications
        // removes 30
        list.remove(2);
        // removes 20
        list.remove(1);
        // removes 10
        list.remove(0);
        assertTrue(list.isEmpty(), "List should be empty after removing all elements individually");
    }

    /**
     * addAll() should make the list non‑empty.
     */
    @Test
    void isEmpty_afterAddAll() {
        Collection<Integer> toAdd = Arrays.asList(1, 2, 3, 4);
        list.addAll(toAdd);
        assertFalse(list.isEmpty(), "List should not be empty after addAll()");
    }

    /**
     * removeAll() that clears the list should result in emptiness.
     */
    @Test
    void isEmpty_afterRemoveAllClearsList() {
        list.addAll(Arrays.asList(5, 6, 7));
        // removeAll with a collection containing exactly the current elements
        list.removeAll(Arrays.asList(5, 6, 7));
        assertTrue(list.isEmpty(), "List should be empty after removeAll() clears it");
    }

    /**
     * retainAll() with an empty collection should empty the list.
     */
    @Test
    void isEmpty_afterRetainAllEmptyCollection() {
        list.addAll(Arrays.asList(8, 9, 10));
        list.retainAll(Collections.emptyList());
        assertTrue(list.isEmpty(), "List should be empty after retainAll() with empty collection");
    }

    /**
     * iterator.remove() should correctly update emptiness state.
     */
    @Test
    void isEmpty_afterIteratorRemove() {
        list.add(99);
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext(), "Iterator should have an element");
        it.next();
        // removes the sole element
        it.remove();
        assertTrue(list.isEmpty(), "List should be empty after iterator.remove()");
    }

    /**
     * subList.clear() should clear the underlying list.
     */
    @Test
    void isEmpty_afterSubListClear() {
        list.addAll(Arrays.asList(11, 12, 13, 14));
        // subList covering the whole list
        List<Integer> sub = list.subList(0, list.size());
        sub.clear();
        assertTrue(list.isEmpty(), "List should be empty after clearing its subList");
    }

    /**
     * Visibility under concurrent modification using a latch.
     */
    @Test
    void isEmpty_visibilityDuringConcurrentAdd() throws Exception {
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch addDoneLatch = new CountDownLatch(1);
        executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                // wait until main thread is ready
                startLatch.await();
                // perform write under lock
                list.add(123);
            } finally {
                // signal that add is complete
                addDoneLatch.countDown();
            }
            return null;
        });
        // Ensure the background thread is waiting
        // let the background thread proceed
        startLatch.countDown();
        // Wait a tiny moment to increase the chance that the write lock is held
        Thread.sleep(10);
        // At this point the add may still be in progress; isEmpty must respect the lock
        boolean empty = list.isEmpty();
        // The list should not be empty because the add will complete before the read lock releases
        assertFalse(empty, "isEmpty() must see the element added by the concurrent thread");
        // Clean up
        addDoneLatch.await();
        executor.shutdownNow();
    }

    /**
     * Underlying list throws UnsupportedOperationException – should propagate.
     */
    @Test
    void isEmpty_underlyingListThrowsUnsupportedOperationException() {
        List<Integer> badList = new List<Integer>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new UnsupportedOperationException("isEmpty not supported");
            }

            // Minimal stub implementations for the remaining List methods
            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Integer integer) {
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
            public boolean addAll(Collection<? extends Integer> c) {
                return false;
            }

            @Override
            public boolean addAll(int index, Collection<? extends Integer> c) {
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
            public Integer get(int index) {
                return null;
            }

            @Override
            public Integer set(int index, Integer element) {
                return null;
            }

            @Override
            public void add(int index, Integer element) {
            }

            @Override
            public Integer remove(int index) {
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
            public ListIterator<Integer> listIterator() {
                return Collections.emptyListIterator();
            }

            @Override
            public ListIterator<Integer> listIterator(int index) {
                return Collections.emptyListIterator();
            }

            @Override
            public List<Integer> subList(int fromIndex, int toIndex) {
                return Collections.emptyList();
            }
        };
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(badList);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, wrapper::isEmpty);
        assertEquals("isEmpty not supported", ex.getMessage());
    }

    /**
     * Underlying list throws NullPointerException – should propagate.
     */
    @Test
    void isEmpty_underlyingListThrowsNullPointerException() {
        List<Integer> badList = new List<Integer>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                throw new NullPointerException("null state");
            }

            // Stub the rest as above
            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Integer integer) {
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
            public boolean addAll(Collection<? extends Integer> c) {
                return false;
            }

            @Override
            public boolean addAll(int index, Collection<? extends Integer> c) {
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
            public Integer get(int index) {
                return null;
            }

            @Override
            public Integer set(int index, Integer element) {
                return null;
            }

            @Override
            public void add(int index, Integer element) {
            }

            @Override
            public Integer remove(int index) {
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
            public ListIterator<Integer> listIterator() {
                return Collections.emptyListIterator();
            }

            @Override
            public ListIterator<Integer> listIterator(int index) {
                return Collections.emptyListIterator();
            }

            @Override
            public List<Integer> subList(int fromIndex, int toIndex) {
                return Collections.emptyList();
            }
        };
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(badList);
        NullPointerException ex = assertThrows(NullPointerException.class, wrapper::isEmpty);
        assertEquals("null state", ex.getMessage());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicScenarios")
    void isEmpty_basicParameterized(int[] values, boolean expected, String description) {
        // reset list for each case (handled by @BeforeEach)
        if (values.length > 0) {
            for (int v : values) {
                list.add(v);
            }
        } else {
            // keep it empty
        }
        if (description.contains("clear")) {
            list.clear();
        }
        assertEquals(expected, list.isEmpty(), description);
    }
}