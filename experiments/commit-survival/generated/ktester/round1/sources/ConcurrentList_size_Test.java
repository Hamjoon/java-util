package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_size_Test {

    /**
     * Instance under test – a fresh list for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * Executor used only for the concurrency test; created per‑test to keep isolation.
     */
    private ExecutorService executor;

    @BeforeEach
    void setupBeforeEach() {
        // By default test a freshly constructed, empty ConcurrentList.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully shut down the executor if it was created.
        if (executor != null) {
            executor.shutdownNow();
            try {
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            executor = null;
        }
    }

    static Stream<Arguments> additionScenarios() {
        return Stream.of(Arguments.of(List.of(1, 2, 3), 3, "add(E) three times"), Arguments.of(List.of(1, 2, 3, 4, 5), 5, "add(int,E) at specific positions"));
    }

    @Test
    void size_ShouldBeZero_OnNewList() {
        // given – a newly created list (already set up in @BeforeEach)
        // when
        int size = list.size();
        // then
        assertEquals(0, size, "A newly created ConcurrentList must report size 0");
    }

    @Test
    void size_ShouldReflectNumberOfElements_AfterAdds() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        int size = list.size();
        // then
        assertEquals(3, size, "Size must equal the number of added elements");
    }

    @Test
    void size_ShouldDecrease_AfterRemoval() {
        // given
        list.addAll(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, list.size(), "Pre‑condition check");
        // when
        // remove element '2'
        list.remove(Integer.valueOf(2));
        // then
        assertEquals(3, list.size(), "Size must decrease after a successful removal");
    }

    @Test
    void size_ShouldWork_WithWrappedList() {
        // given – a mutable backing list that we wrap
        List<Integer> backing = new ArrayList<>(Arrays.asList(5, 6, 7));
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // when / then
        assertEquals(3, wrapped.size(), "Wrapped list should report the size of its backing collection");
        // mutate the backing list directly and verify the view updates
        backing.add(8);
        assertEquals(4, wrapped.size(), "Size must reflect changes made to the underlying list");
    }

    @Test
    void size_ShouldBeThreadSafe_UnderConcurrentAdds() throws InterruptedException {
        // given
        int totalAdds = 10_000;
        executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(totalAdds);
        for (int i = 0; i < totalAdds; i++) {
            final int value = i;
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    list.add(value);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // when
        // release all worker threads
        startLatch.countDown();
        assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "All add tasks should finish in time");
        // then
        assertEquals(totalAdds, list.size(), "ConcurrentList must report the exact number of elements added concurrently");
    }

    @Test
    void size_ShouldThrowWhenConstructedWithNullBackingList() {
        // given / when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<Integer>(null));
        assertEquals("List cannot be null", ex.getMessage(), "Constructor must reject a null backing list with a clear message");
    }

    @ParameterizedTest(name = "size after adding elements – {2}")
    @MethodSource("additionScenarios")
    void size_AfterAddingElements(List<Integer> elements, int expectedSize, String description) {
        // given
        if (description.contains("add(E)")) {
            elements.forEach(list::add);
        } else {
            // add at specific indices to create the same final list
            // start with one element to have a valid index
            list.add(0, 1);
            list.add(1, 2);
            list.add(2, 3);
            list.add(3, 4);
            list.add(4, 5);
        }
        // when
        int size = list.size();
        // then
        assertEquals(expectedSize, size, description);
    }

    @Test
    void size_AfterRemovalByIndex() {
        // given
        list.addAll(Arrays.asList(10, 20, 30));
        assertEquals(3, list.size());
        // when
        // remove first element
        list.remove(0);
        // then
        assertEquals(2, list.size(), "Removing by index should decrement size");
    }

    @Test
    void size_AfterRemovalByObject() {
        // given
        list.addAll(Arrays.asList(100, 200));
        assertEquals(2, list.size());
        // when
        list.remove(Integer.valueOf(200));
        // then
        assertEquals(1, list.size(), "Removing by object should decrement size");
    }

    @Test
    void size_AfterClearOperation() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        assertFalse(list.isEmpty());
        // when
        list.clear();
        // then
        assertEquals(0, list.size(), "clear() must result in size 0");
    }

    @Test
    void size_AfterAddAll_Collection() {
        // given
        Collection<Integer> toAdd = Arrays.asList(7, 8, 9, 10);
        // when
        list.addAll(toAdd);
        // then
        assertEquals(4, list.size(), "addAll(Collection) should increase size accordingly");
    }

    @Test
    void size_AfterAddAll_WithIndex() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> extra = Arrays.asList(4, 5, 6);
        // when
        list.addAll(1, extra);
        // then
        assertEquals(6, list.size(), "addAll(int,Collection) must reflect total element count");
    }

    @Test
    void size_AfterRemoveAll() {
        // given
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        // when
        list.removeAll(toRemove);
        // then
        assertEquals(3, list.size(), "removeAll should leave only the non‑removed elements");
    }

    @Test
    void size_AfterRetainAll() {
        // given
        list.addAll(Arrays.asList(10, 20, 30, 40, 50));
        Collection<Integer> toRetain = Arrays.asList(20, 40);
        // when
        list.retainAll(toRetain);
        // then
        assertEquals(2, list.size(), "retainAll should keep only the specified elements");
    }

    @Test
    void size_AfterIteratorRemove() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        // point to first element
        it.next();
        // when
        it.remove();
        // then
        assertEquals(2, list.size(), "Iterator.remove() must decrease the list size");
    }

    @Test
    void size_AfterListIteratorAdd() {
        // given
        list.addAll(Arrays.asList(100, 200));
        // position after first element
        ListIterator<Integer> li = list.listIterator(1);
        // when
        li.add(150);
        // then
        assertEquals(3, list.size(), "listIterator.add() should increase size by one");
    }

    @Test
    void size_AfterSet_NoChange() {
        // given
        list.addAll(Arrays.asList(5, 6, 7));
        // when
        list.set(0, 55);
        // then
        assertEquals(3, list.size(), "set() does not modify the list length");
    }

    @Test
    void size_AfterSubListClear() {
        // given
        list.addAll(Arrays.asList(0, 1, 2, 3, 4));
        // should contain 1,2,3
        List<Integer> sub = list.subList(1, 4);
        // when
        sub.clear();
        // then
        assertEquals(2, list.size(), "Clearing the subList must affect the original list size");
    }

    @Test
    void size_ReflectsExternalUnderlyingListChanges() {
        // given
        List<Integer> raw = new ArrayList<>(Arrays.asList(1, 2, 3, 4));
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(raw);
        assertEquals(4, wrapped.size());
        // when
        raw.add(5);
        // then
        assertEquals(5, wrapped.size(), "ConcurrentList must see external modifications");
    }

    @Test
    void size_PropagatesIntegerMaxValue() {
        // given a custom List that always returns Integer.MAX_VALUE
        List<Integer> maxList = new List<>() {

            @Override
            public int size() {
                return Integer.MAX_VALUE;
            }

            // Minimal stub implementations – only size() is used in this test
            @Override
            public boolean isEmpty() {
                return false;
            }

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
        ConcurrentList<Integer> cl = new ConcurrentList<>(maxList);
        // when / then
        assertEquals(Integer.MAX_VALUE, cl.size(), "size() must propagate Integer.MAX_VALUE from the backing list");
    }

    @Test
    void size_PropagatesNegativeValue() {
        // given a List that returns -1
        List<Integer> negativeList = new AbstractList<>() {

            @Override
            public Integer get(int index) {
                return null;
            }

            @Override
            public int size() {
                return -1;
            }
        };
        ConcurrentList<Integer> cl = new ConcurrentList<>(negativeList);
        // when / then
        assertEquals(-1, cl.size(), "size() should return whatever the backing list returns, even if negative");
    }

    @Test
    void size_IdempotentMultipleCalls() {
        // given
        list.addAll(Arrays.asList(1, 2, 3));
        // when / then
        int first = list.size();
        int second = list.size();
        int third = list.size();
        assertAll(() -> assertEquals(3, first), () -> assertEquals(3, second), () -> assertEquals(3, third), () -> assertEquals(first, second), () -> assertEquals(second, third));
    }

    @Test
    void size_ConsistentUnderConcurrentReadOnlyThreads() throws InterruptedException {
        // given a non‑empty list
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        int readers = 20;
        int iterations = 10_000;
        executor = Executors.newFixedThreadPool(readers);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(readers);
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < readers; i++) {
            executor.submit(() -> {
                try {
                    start.await();
                    for (int j = 0; j < iterations; j++) {
                        int sz = list.size();
                        if (sz < 0) {
                            errors.add(new AssertionError("Negative size observed: " + sz));
                        }
                    }
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    done.countDown();
                }
            });
        }
        // when
        start.countDown();
        assertTrue(done.await(30, TimeUnit.SECONDS), "Reader threads should finish");
        // then
        assertTrue(errors.isEmpty(), () -> "No errors expected, but got: " + errors);
    }

    @Test
    void size_PropagatesRuntimeExceptionFromBackingList() {
        List<Integer> throwingList = new AbstractList<>() {

            @Override
            public Integer get(int index) {
                return null;
            }

            @Override
            public int size() {
                throw new RuntimeException("boom");
            }
        };
        ConcurrentList<Integer> cl = new ConcurrentList<>(throwingList);
        RuntimeException ex = assertThrows(RuntimeException.class, cl::size);
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void size_PropagatesUnsupportedOperationException() {
        List<Integer> throwingList = new AbstractList<>() {

            @Override
            public Integer get(int index) {
                return null;
            }

            @Override
            public int size() {
                throw new UnsupportedOperationException("not supported");
            }
        };
        ConcurrentList<Integer> cl = new ConcurrentList<>(throwingList);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, cl::size);
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void size_PropagatesIllegalStateException() {
        List<Integer> throwingList = new AbstractList<>() {

            @Override
            public Integer get(int index) {
                return null;
            }

            @Override
            public int size() {
                throw new IllegalStateException("illegal state");
            }
        };
        ConcurrentList<Integer> cl = new ConcurrentList<>(throwingList);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cl::size);
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void size_ThrowsNullPointerExceptionWhenBackingListIsNull() throws Exception {
        // Create a normal instance first
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        // Use reflection to set the private 'list' field to null
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(cl, null);
        // Expect NPE when size() tries to delegate to the null list
        assertThrows(NullPointerException.class, cl::size);
    }
}
