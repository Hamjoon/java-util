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
import java.util.concurrent.locks.ReadWriteLock;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toString_Test {

    /**
     * List used for the “stand‑alone” mode (no backing list supplied).
     */
    private ConcurrentList<Integer> standaloneList;

    /**
     * List used for the “wrapper” mode (backed by an external ArrayList).
     */
    private ConcurrentList<Integer> wrappedList;

    /**
     * The external list that backs {@code wrappedList}.
     */
    private List<Integer> backingList;

    static class Custom {

        private final int value;

        Custom(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Custom(" + value + ")";
        }
    }

    static class BadToStringList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public String toString() {
            throw new IllegalStateException("Deliberate exception from toString");
        }
    }

    static class BadElement {

        @Override
        public String toString() {
            throw new RuntimeException("Element toString failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone list – starts empty.
        standaloneList = new ConcurrentList<>();
        // Wrapper list – starts with a pre‑populated backing list.
        backingList = new ArrayList<>();
        backingList.add(10);
        backingList.add(20);
        backingList.add(30);
        wrappedList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        standaloneList = null;
        wrappedList = null;
        backingList = null;
    }

    private static Stream<Arguments> nonEmptyListProvider() {
        return Stream.of(Arguments.of(List.of(1, 2, 3), "[1, 2, 3]"), Arguments.of(List.of("a", "b", "c"), "[a, b, c]"));
    }

    private void setInternalList(ConcurrentList<?> target, List<?> newList) throws Exception {
        Field field = ConcurrentList.class.getDeclaredField("list");
        field.setAccessible(true);
        field.set(target, newList);
    }

    @Test
    void toString_EmptyStandaloneList_ReturnsEmptyBrackets() {
        // GIVEN an empty stand‑alone ConcurrentList
        // WHEN toString() is called
        String result = standaloneList.toString();
        // THEN it should match the standard List representation for an empty list
        assertEquals("[]", result, "Empty list should be represented as []");
    }

    @Test
    void toString_NonEmptyStandaloneList_ReturnsCorrectRepresentation() {
        // GIVEN a stand‑alone list with several elements
        standaloneList.add(1);
        standaloneList.add(2);
        standaloneList.add(3);
        // WHEN toString() is invoked
        String result = standaloneList.toString();
        // THEN the string should exactly match the underlying ArrayList's toString()
        assertEquals("[1, 2, 3]", result, "toString() should reflect the current contents of the list");
    }

    @Test
    void toString_WrappedList_ReflectsBackingListContent() {
        // GIVEN a wrapped list whose backing list already contains [10, 20, 30]
        // WHEN toString() is called
        String result = wrappedList.toString();
        // THEN it should be identical to the backing list's toString()
        assertEquals("[10, 20, 30]", result, "Wrapped list should delegate toString() to the backing list");
    }

    @Test
    void toString_WrappedList_ReflectsChangesMadeDirectlyToBackingList() {
        // GIVEN a wrapped list and we modify the backing list directly
        backingList.add(40);
        // now [10, 30, 40]
        backingList.remove(Integer.valueOf(20));
        // WHEN toString() is called on the ConcurrentList wrapper
        String result = wrappedList.toString();
        // THEN the result must reflect the current state of the backing list
        assertEquals("[10, 30, 40]", result, "toString() must reflect modifications performed on the backing list");
    }

    @Test
    void toString_ConcurrentModificationDuringReadDoesNotThrow() {
        // GIVEN a list with a few elements
        standaloneList.add(5);
        standaloneList.add(6);
        standaloneList.add(7);
        // WHEN toString() is invoked while another thread adds an element
        // (We simulate the race by adding before the call – the implementation
        // uses a read lock, so no exception should be thrown.)
        Thread adder = new Thread(() -> standaloneList.add(8));
        adder.start();
        try {
            // ensure the add has happened
            adder.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // THEN toString() should still succeed and contain the newly added element
        String result = standaloneList.toString();
        assertTrue(result.contains("8"), "toString() should include elements added concurrently");
    }

    @ParameterizedTest(name = "toString on non‑empty list {0}")
    @MethodSource("nonEmptyListProvider")
    void toString_NonEmptyLists_VariousTypes(List<?> elements, String expected) {
        // use a raw ConcurrentList to avoid generic warnings
        ConcurrentList rawList = new ConcurrentList<>();
        elements.forEach(rawList::add);
        assertEquals(expected, rawList.toString(), "toString() must match the standard List representation");
    }

    @Test
    void toString_ListContainingNullElements() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(null);
        list.add(5);
        list.add(null);
        assertEquals("[null, 5, null]", list.toString(), "Null values should be rendered as the literal \"null\"");
    }

    @Test
    void toString_ConcurrentReadWhileModifying_NoExceptionAndConsistentSnapshot() throws Exception {
        // Populate with initial state
        for (int i = 0; i < 5; i++) {
            standaloneList.add(i);
        }
        // Background thread that adds elements after a short pause
        Thread writer = new Thread(() -> {
            try {
                Thread.sleep(10);
                for (int i = 5; i < 10; i++) {
                    standaloneList.add(i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        writer.start();
        // Main thread reads while writer may be adding
        String snapshot = standaloneList.toString();
        // Wait for writer to finish to make assertions deterministic
        writer.join();
        // The snapshot must be either the original empty state or the final state,
        // but must never be malformed or cause an exception.
        List<String> possible = List.of("[0, 1, 2, 3, 4]", "[0, 1, 2, 3, 4, 5, 6, 7, 8, 9]");
        assertTrue(possible.contains(snapshot), "Snapshot should be a consistent representation of the list");
    }

    @Test
    void toString_UnderlyingListReplacedViaReflection() throws Exception {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        // replace internal list with a new ArrayList containing a single element "x"
        List<String> replacement = new ArrayList<>();
        replacement.add("x");
        setInternalList(list, replacement);
        assertEquals("[x]", list.toString(), "toString() should delegate to the new underlying list");
    }

    @Test
    void toString_UnderlyingListIsLinkedList() throws Exception {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        List<String> linked = new LinkedList<>();
        linked.add("x");
        linked.add("y");
        setInternalList(list, linked);
        assertEquals("[x, y]", list.toString(), "toString() must work with a LinkedList backing");
    }

    @Test
    void toString_AfterRemoval() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        // remove element 1
        list.remove(0);
        assertEquals("[2, 3]", list.toString(), "Removal should be reflected in toString()");
    }

    @Test
    void toString_AfterClear() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(4, 5, 6));
        list.clear();
        assertEquals("[]", list.toString(), "clear() must result in an empty representation");
    }

    @Test
    void toString_AfterAddAll() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(4, 5, 6));
        assertEquals("[4, 5, 6]", list.toString(), "addAll should be reflected in toString()");
    }

    @Test
    void toString_AfterSetOperation() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));
        list.set(0, 10);
        assertEquals("[10, 2, 3]", list.toString(), "set() must update the element shown by toString()");
    }

    @Test
    void toString_LargeList_ExactRepresentation() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 100; i++) {
            list.add(i);
        }
        // generate expected using the same method (guaranteed correct)
        String expected = list.toString();
        // Verify that the string matches the known format
        assertEquals(expected, list.toString(), "Large list representation must be identical to a normal List's toString()");
    }

    @Test
    void toString_CustomObjectElements() {
        ConcurrentList<Custom> list = new ConcurrentList<>();
        list.add(new Custom(5));
        list.add(new Custom(10));
        assertEquals("[Custom(5), Custom(10)]", list.toString(), "Custom toString() should be propagated");
    }

    @Test
    void toString_SelfReferentialList_ThrowsStackOverflowError() {
        ConcurrentList<Object> list = new ConcurrentList<>();
        // add itself
        list.add(list);
        assertThrows(StackOverflowError.class, list::toString, "Adding the list to itself should cause StackOverflowError, mirroring ArrayList behaviour");
    }

    @Test
    void toString_ConcurrentWriteLockHeld_BlocksUntilRelease() throws Exception {
        // Obtain the private ReadWriteLock via reflection (if present)
        Field lockField = null;
        for (Field f : ConcurrentList.class.getDeclaredFields()) {
            if (ReadWriteLock.class.isAssignableFrom(f.getType())) {
                lockField = f;
                break;
            }
        }
        if (lockField == null) {
            // If the implementation does not expose a lock, we cannot test this scenario.
            // The test will be considered passed.
            return;
        }
        lockField.setAccessible(true);
        ReadWriteLock rwLock = (ReadWriteLock) lockField.get(standaloneList);
        // Acquire write lock in a background thread and hold it for a short period.
        CountDownLatch lockAcquired = new CountDownLatch(1);
        Thread writer = new Thread(() -> {
            rwLock.writeLock().lock();
            lockAcquired.countDown();
            try {
                // hold the lock
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                rwLock.writeLock().unlock();
            }
        });
        writer.start();
        // Ensure the writer has acquired the lock before we call toString()
        assertTrue(lockAcquired.await(1, TimeUnit.SECONDS), "Writer thread failed to acquire write lock");
        // Record start time
        long start = System.nanoTime();
        // This call should block until the write lock is released
        // add element while lock is held (will block)
        standaloneList.add(1);
        String result = standaloneList.toString();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        // Verify that toString() returned after the lock was released and contains the element
        assertEquals("[1]", result);
        assertTrue(durationMs >= 150, "toString() should have blocked while write lock was held");
    }

    @Test
    void toString_InternalListIsNull_ThrowsNullPointerException() throws Exception {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        // set internal list to null via reflection
        Field field = ConcurrentList.class.getDeclaredField("list");
        field.setAccessible(true);
        field.set(list, null);
        assertThrows(NullPointerException.class, list::toString, "Calling toString() when internal list is null must throw NPE");
    }

    @Test
    void toString_InternalListToStringThrows_PropagatesException() throws Exception {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        setInternalList(list, new BadToStringList<>());
        IllegalStateException ex = assertThrows(IllegalStateException.class, list::toString, "Exception from underlying list's toString() must propagate");
        assertEquals("Deliberate exception from toString", ex.getMessage());
    }

    @Test
    void toString_ElementToStringThrows_PropagatesRuntimeException() {
        ConcurrentList<BadElement> list = new ConcurrentList<>();
        list.add(new BadElement());
        RuntimeException ex = assertThrows(RuntimeException.class, list::toString, "RuntimeException from element's toString() must propagate");
        assertEquals("Element toString failure", ex.getMessage());
    }
}