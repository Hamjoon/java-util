package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toString_Test {

    /**
     * fields used by the tests
     */
    private ConcurrentList<Integer> emptyStandalone;

    private ConcurrentList<Integer> populatedStandalone;

    private ConcurrentList<String> wrapperList;

    /**
     * a mock that will be supplied to the wrapper constructor
     */
    @Mock
    private List<String> mockedBackingList;

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone lists (use the default constructor)
        emptyStandalone = new ConcurrentList<>();
        populatedStandalone = new ConcurrentList<>();
        populatedStandalone.add(1);
        populatedStandalone.add(2);
        populatedStandalone.add(3);
        // Wrapper list – the mock will be injected via the constructor
        // The mock is already created by MockitoExtension
        wrapperList = new ConcurrentList<>(mockedBackingList);
    }

    private static Stream<Arguments> nonEmptyListProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)), "[1, 2, 3]"), Arguments.of(new ArrayList<>(Arrays.asList("a", "b", "c")), "[a, b, c]"));
    }

    @Test
    void toString_EmptyStandalone_ReturnsEmptyBrackets() {
        assertEquals("[]", emptyStandalone.toString(), "toString() on an empty ConcurrentList should return \"[]\"");
    }

    @Test
    void toString_PopulatedStandalone_ReturnsListRepresentation() {
        assertEquals("[1, 2, 3]", populatedStandalone.toString(), "toString() should reflect the elements stored in the list");
    }

    @Test
    void toString_WithNullElements_ReturnsCorrectRepresentation() {
        ConcurrentList<String> listWithNulls = new ConcurrentList<>();
        listWithNulls.add(null);
        listWithNulls.add("a");
        listWithNulls.add(null);
        assertEquals("[null, a, null]", listWithNulls.toString(), "toString() must correctly render null elements");
    }

    @Test
    void toString_WrapperDelegatesToBackingList() {
        // Arrange: define what the mock should return when its toString() is called
        when(mockedBackingList.toString()).thenReturn("[mocked, list]");
        // Act
        String result = wrapperList.toString();
        // Assert: the result must be exactly what the backing list returned
        assertEquals("[mocked, list]", result, "ConcurrentList.toString() should delegate to the wrapped list's toString()");
        // NOTE: Mockito no longer allows verification of toString() because it is
        // invoked implicitly by many JVM operations. The verification step has been
        // removed to keep the test compatible with current Mockito versions.
    }

    @ParameterizedTest(name = "toString on wrapper list with underlying {0}")
    @MethodSource("nonEmptyListProvider")
    void toString_NonEmptyWrapperList_ReturnsUnderlyingToString(List<?> backing, String expected) {
        // Wrap the supplied backing list
        ConcurrentList<?> concurrent = new ConcurrentList<>(backing);
        assertEquals(expected, concurrent.toString(), "toString() must delegate to the underlying list's toString()");
    }

    @Test
    void toString_WrapperWithNullElements_ReturnsCorrectRepresentation() {
        List<String> backing = new ArrayList<>(Arrays.asList(null, "x", null));
        ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
        assertEquals("[null, x, null]", concurrent.toString(), "Null entries must be rendered as the literal \"null\"");
    }

    @Test
    void toString_DoesNotModifyUnderlyingCollection() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(10, 20));
        ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
        // Capture size before the call
        int sizeBefore = concurrent.size();
        // Invoke toString()
        String result = concurrent.toString();
        // Verify result and that size is unchanged
        assertEquals("[10, 20]", result, "toString() should produce the correct representation");
        assertEquals(sizeBefore, concurrent.size(), "Calling toString() must not alter the size of the underlying collection");
    }

    @Test
    void toString_ConcurrentModificationDoesNotAffectSnapshot() throws Exception {
        // Prepare a backing list with two elements
        List<String> backing = new CopyOnWriteArrayList<>(Arrays.asList("first", "second"));
        ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
        // Latch to make sure the writer thread starts after toString() has acquired the read lock
        CountDownLatch startWriter = new CountDownLatch(1);
        CountDownLatch writerDone = new CountDownLatch(1);
        // Writer thread that attempts to add an element after a short pause
        Thread writer = new Thread(() -> {
            try {
                // wait until main thread signals
                startWriter.await();
                // This add will acquire the write lock; it should happen *after* the snapshot is taken
                concurrent.add("third");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                writerDone.countDown();
            }
        });
        writer.start();
        // Main thread: invoke toString() while the writer is blocked on the latch
        String snapshot;
        synchronized (concurrent) {
            // ensure ordering; not strictly needed but clarifies intent
            // allow writer to proceed (it will block on write lock)
            startWriter.countDown();
            // should capture snapshot before writer's add
            snapshot = concurrent.toString();
        }
        // Wait for writer to finish
        writerDone.await();
        // Verify that snapshot does NOT contain the concurrently added element
        assertEquals("[first, second]", snapshot, "toString() must return a consistent snapshot despite concurrent writes");
        // Also verify that the underlying list now contains the new element
        assertTrue(backing.contains("third"), "Writer thread should have successfully added the element after toString() completed");
    }

    @Test
    void toString_AfterClear_ReturnsEmptyBrackets() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(5, 6, 7));
        ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
        // clear the list
        concurrent.clear();
        assertEquals("[]", concurrent.toString(), "After clear(), toString() must reflect the emptied state");
    }

    @Test
    void toString_NullBackingList_ThrowsNullPointerException() {
        // Construct with a null backing list – the constructor accepts null (as per implementation)
        ConcurrentList<Object> concurrent = new ConcurrentList<>(null);
        // The lambda inside toString() will dereference the null list, causing NPE
        assertThrows(NullPointerException.class, concurrent::toString, "Calling toString() on a ConcurrentList with a null backing list should throw NPE");
    }

    @Test
    void toString_NullBackingList_ThrowsIllegalArgumentException() {
        // Construct with a null backing list – the constructor does not accept null
        assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<>(null), "Constructing a ConcurrentList with a null backing list should throw IllegalArgumentException");
    }
}
