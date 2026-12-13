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
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toArray_Test {

    private ConcurrentList<Integer> emptyList;

    private ConcurrentList<Integer> populatedList;

    private ConcurrentList<Integer> wrappedList;

    /**
     * List implementation whose {@code toArray()} always throws a RuntimeException.
     */
    private static class ThrowingList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public Object[] toArray() {
            throw new RuntimeException("supplier failure");
        }
    }

    /**
     * Backing list that blocks inside {@code toArray()} until a latch is released.
     * Used to test that a concurrent writer cannot affect the snapshot.
     */
    private static class BlockingList<E> extends AbstractList<E> {

        private final List<E> delegate = new ArrayList<>();

        private final CountDownLatch startLatch;

        private final CountDownLatch finishLatch;

        BlockingList(CountDownLatch startLatch, CountDownLatch finishLatch) {
            this.startLatch = startLatch;
            this.finishLatch = finishLatch;
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public Object[] toArray() {
            // Signal that we have entered toArray() (read lock acquired)
            startLatch.countDown();
            try {
                // Wait a short moment to give the writer thread a chance to attempt a write.
                // The writer will block because the read lock is held.
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
            // Return a snapshot of the current delegate content.
            return delegate.toArray();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // List created with the no‑arg constructor – starts empty
        emptyList = new ConcurrentList<>();
        // List created with the no‑arg constructor and then populated
        populatedList = new ConcurrentList<>();
        populatedList.add(10);
        populatedList.add(20);
        populatedList.add(30);
        // List that wraps an existing ArrayList instance
        List<Integer> backing = new ArrayList<>();
        backing.add(100);
        backing.add(200);
        wrappedList = new ConcurrentList<>(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        emptyList = null;
        populatedList = null;
        wrappedList = null;
    }

    static Stream<Arguments> basicFunctionalityProvider() {
        // 1. empty list – already covered but kept for completeness
        ConcurrentList<String> empty = new ConcurrentList<>();
        // 2. list with null element
        ConcurrentList<Object> withNull = new ConcurrentList<>();
        withNull.add("alpha");
        withNull.add("beta");
        withNull.add(null);
        withNull.add(42);
        // 3. snapshot test – modify after toArray()
        ConcurrentList<String> snapshot = new ConcurrentList<>();
        snapshot.add("first");
        snapshot.add("second");
        // 4. exception propagation – custom list that throws
        ConcurrentList<String> exceptionList = new ConcurrentList<>(new ThrowingList<>());
        return Stream.of(Arguments.of("Empty list should yield empty array", empty, new Object[0]), Arguments.of("List containing null should preserve it", withNull, new Object[] { "alpha", "beta", null, 42 }), Arguments.of("Snapshot: toArray must not see later additions", snapshot, new Object[] { "first", "second" }), Arguments.of("Exception propagation: RuntimeException should be re‑thrown", exceptionList, // expected is null because we expect exception
        null));
    }

    @Test
    void toArray_onEmptyList_returnsEmptyArray() {
        Object[] result = emptyList.toArray();
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array length should be 0 for an empty list");
    }

    @Test
    void toArray_onPopulatedList_returnsCorrectElementsInOrder() {
        Object[] result = populatedList.toArray();
        // Expected order must match insertion order
        Object[] expected = new Object[] { 10, 20, 30 };
        assertArrayEquals(expected, result, "toArray should return elements in list order");
    }

    @Test
    void toArray_returnsNewArrayInstanceEachCall() {
        Object[] first = populatedList.toArray();
        Object[] second = populatedList.toArray();
        // The two arrays should be equal in content but not the same instance
        assertArrayEquals(first, second, "Both calls should produce equal content");
        assertNotSame(first, second, "Each call must return a new array instance");
    }

    @Test
    void toArray_modifyingReturnedArrayDoesNotAffectList() {
        Object[] array = populatedList.toArray();
        // mutate the returned array
        array[0] = 999;
        // The underlying list must remain unchanged
        assertEquals(10, populatedList.get(0), "Modifying the returned array must not affect the list");
    }

    @Test
    void toArray_onWrappedListReflectsUnderlyingListChanges() {
        // The wrapped list currently contains 100, 200
        Object[] before = wrappedList.toArray();
        assertArrayEquals(new Object[] { 100, 200 }, before, "Initial content from wrapped list");
        // Modify the underlying list directly
        // (We have a reference to the original backing list via reflection‑free means:
        //  we added elements through the ConcurrentList API, which forwards to the same list.)
        wrappedList.add(300);
        wrappedList.add(400);
        Object[] after = wrappedList.toArray();
        assertArrayEquals(new Object[] { 100, 200, 300, 400 }, after, "toArray must reflect changes made after the list was wrapped");
    }

    @Test
    void toArray_whenListContainsNullElements_includesNulls() {
        ConcurrentList<String> listWithNulls = new ConcurrentList<>();
        listWithNulls.add("A");
        listWithNulls.add(null);
        listWithNulls.add("B");
        Object[] result = listWithNulls.toArray();
        assertArrayEquals(new Object[] { "A", null, "B" }, result, "toArray must preserve null elements in their positions");
    }

    /**
     * Basic functionality – several variations supplied via a parameterized test.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void toArray_basicFunctionality(String description, ConcurrentList<?> list, Object[] expected) {
        Object[] result = list.toArray();
        assertArrayEquals(expected, result, description);
    }

    @Test
    void toArray_snapshotDoesNotIncludeLaterAdditions() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");
        // capture snapshot
        Object[] snapshot = list.toArray();
        // modify after snapshot
        list.add("third");
        // snapshot must stay unchanged
        assertArrayEquals(new Object[] { "first", "second" }, snapshot, "Array returned by toArray must be a snapshot, not affected by later modifications");
    }

    @Test
    void toArray_propagatesExceptionFromUnderlyingList() {
        // The custom list always throws RuntimeException from toArray()
        ConcurrentList<String> list = new ConcurrentList<>(new ThrowingList<>());
        RuntimeException ex = assertThrows(RuntimeException.class, list::toArray, "toArray should propagate RuntimeException from the underlying list");
        assertEquals("supplier failure", ex.getMessage(), "Exception message must be preserved");
    }

    /**
     * Verify that each call returns a distinct array instance (already covered,
     * but this test adds an explicit assertion for clarity).
     */
    @Test
    void toArray_distinctArrayInstances() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("x");
        list.add("y");
        Object[] first = list.toArray();
        Object[] second = list.toArray();
        assertArrayEquals(new Object[] { "x", "y" }, first);
        assertArrayEquals(new Object[] { "x", "y" }, second);
        assertNotSame(first, second, "Each call must return a new array instance");
    }

    /**
     * Large list handling – 10 000 elements.
     */
    @Test
    void toArray_largeList_returnsCompleteSnapshot() {
        ConcurrentList<Integer> large = new ConcurrentList<>();
        int size = 10_000;
        for (int i = 0; i < size; i++) {
            large.add(i);
        }
        Object[] result = large.toArray();
        assertEquals(size, result.length, "Array length must match list size");
        assertEquals(0, result[0], "First element should be 0");
        assertEquals(size - 1, result[size - 1], "Last element should be size‑1");
    }

    /**
     * Concurrent modification safety – a writer thread attempts to add after
     * the read lock has been acquired inside toArray().
     */
    @Test
    void toArray_concurrentModificationSafety_snapshotIsUnaffected() throws Exception {
        // Latch that lets the writer thread wait until toArray() has started.
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(1);
        // Custom backing list whose toArray() blocks on startLatch.
        BlockingList<Integer> backing = new BlockingList<>(startLatch, finishLatch);
        ConcurrentList<Integer> list = new ConcurrentList<>(backing);
        list.add(1);
        list.add(2);
        // Start a thread that will add an element after toArray() has begun.
        Thread writer = new Thread(() -> {
            try {
                // Wait until toArray() signals that it has entered the read lock.
                startLatch.await();
                // this write will be blocked by the read lock inside toArray()
                list.add(99);
                // signal that write completed
                finishLatch.countDown();
            } catch (InterruptedException ignored) {
            }
        });
        writer.start();
        // The call to toArray() should return a snapshot that does NOT contain 99.
        Object[] snapshot = list.toArray();
        // Ensure writer thread has finished before assertions (avoid test flakiness).
        writer.join(1000);
        assertArrayEquals(new Object[] { 1, 2 }, snapshot, "Snapshot must not include element added after toArray() started");
    }

    /**
     * After clearing the list, toArray() must return an empty array even if the
     * list previously held elements.
     */
    @Test
    void toArray_snapshotAfterClear_returnsEmptyArray() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("temp");
        list.add("data");
        // now empty
        list.clear();
        Object[] result = list.toArray();
        assertEquals(0, result.length, "Cleared list should yield empty array");
    }

    /**
     * Instantiating ConcurrentList with a null backing list should cause
     * NullPointerException when toArray() is invoked (the internal field is null).
     */
    @Test
    void toArray_nullUnderlyingList_throwsNPE() throws Exception {
        // Create a normal instance then use reflection to null out the private 'list' field.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        Field field = ConcurrentList.class.getDeclaredField("list");
        field.setAccessible(true);
        // force null backing list
        field.set(list, null);
        assertThrows(NullPointerException.class, list::toArray, "Calling toArray() with a null backing list must throw NPE");
    }
}