import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_clear_Test {

    /**
     * Instance used for the “real‑list” verification tests.
     */
//     private ConcurrentList<Integer> realList;

    /**
     * Mocked backing list used to verify delegation.
     */
    @Mock
    private List<Integer> mockBackingList;

    /**
     * Simple runtime exception used in a few tests.
     */
    class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    /**
     * List implementation that throws on {@code clear()}.
     */
    class ThrowingList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new IndexOutOfBoundsException();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public void clear() {
            throw new CustomRuntimeException("clear failed");
        }
    }

    /**
     * Runtime exception used for the custom‑throwing list test.
     */
    class LocalCustomRuntimeException extends RuntimeException {

        LocalCustomRuntimeException(String msg) {
            super(msg);
        }
    }

    /**
     * List implementation that throws a {@link LocalCustomRuntimeException} on {@code clear()}.
     */
    class LocalThrowingList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new IndexOutOfBoundsException();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public void clear() {
            throw new LocalCustomRuntimeException("clear failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test that needs a real list.
//         realList = new ConcurrentList<>();
    }

    @Test
    void clearEmptiesAListWithElements() {
        // given – a list with several elements
        realList.add(10);
        realList.add(20);
        realList.add(30);
        Assertions.assertEquals(3, realList.size(), "Pre‑condition: list should contain three elements");
        // when – clear is invoked
        realList.clear();
        // then – the list is empty and size is zero
        Assertions.assertTrue(realList.isEmpty(), "List should be empty after clear()");
        Assertions.assertEquals(0, realList.size(), "Size should be 0 after clear()");
    }

    @Test
    void clearOnAlreadyEmptyListDoesNotThrow() {
        // given – an empty list
        Assertions.assertTrue(realList.isEmpty(), "Pre‑condition: list starts empty");
        // when – clear is invoked
        realList.clear();
        // then – still empty and no exception thrown
        Assertions.assertTrue(realList.isEmpty(), "List should remain empty after clear()");
        Assertions.assertEquals(0, realList.size(), "Size should still be 0 after clear()");
    }

//     @Test
//     void clearDelegatesToWrappedList() {
//         // given – a ConcurrentList that wraps a mocked backing list
//         ConcurrentList<Integer> wrapped = new ConcurrentList<>(mockBackingList);
//         // when – clear is invoked on the wrapper
//         wrapped.clear();
//         // then – verify that the underlying list's clear() was called exactly once
//         verify(mockBackingList, times(1)).clear();
//         // No other interactions should have occurred.
//         verifyNoMoreInteractions(mockBackingList);
//     }

    @Test
    void clearRemovesNullElements() {
        // given – list containing nulls and non‑null values
        realList.add(null);
        realList.add(1);
        realList.add(null);
        realList.add(2);
        Assertions.assertEquals(4, realList.size(), "Pre‑condition: list should contain four elements (including nulls)");
        // when – clear is invoked
        realList.clear();
        // then – list is empty regardless of null entries
        Assertions.assertTrue(realList.isEmpty(), "List should be empty after clear()");
        Assertions.assertEquals(0, realList.size(), "Size should be 0 after clear()");
    }

    @Test
    void clearOnSingleElementList() {
        // given – list with exactly one element
        realList.add(42);
        Assertions.assertEquals(1, realList.size(), "Pre‑condition: list should contain one element");
        // when – clear is invoked
        realList.clear();
        // then – list becomes empty
        Assertions.assertTrue(realList.isEmpty(), "List should be empty after clear()");
        Assertions.assertEquals(0, realList.size(), "Size should be 0 after clear()");
    }

    @Test
    void clearAfterObtainingIterator() {
        // given – a non‑empty list and an iterator obtained before clear
        realList.add(5);
        realList.add(10);
        Iterator<Integer> iterator = realList.iterator();
        Assertions.assertTrue(iterator.hasNext(), "Pre‑condition: iterator should have elements");
        // when – clear is invoked
        realList.clear();
        // then – iterator should reflect cleared state (hasNext == false)
        Assertions.assertFalse(iterator.hasNext(), "Iterator should have no remaining elements after clear()");
        Assertions.assertEquals(0, realList.size(), "List size must be 0 after clear()");
    }

//     @Test
//     void clearWhileOtherThreadsAreAddingElements() throws Exception {
//         // given – a list that will be concurrently modified
//         ConcurrentList<Integer> concurrentList = new ConcurrentList<>();
//         // Thread that repeatedly adds elements
//         Runnable adder = () -> {
//             for (int i = 0; i < 10000; i++) {
//                 concurrentList.add(i);
//             }
//         };
//         // Thread that clears the list after a short pause
//         Runnable clearer = () -> {
//             try {
//                 // Ensure some adds happen before clear
//                 Thread.sleep(10);
//             } catch (InterruptedException ignored) {
//             }
//             concurrentList.clear();
//         };
//         Thread t1 = new Thread(adder);
//         Thread t2 = new Thread(clearer);
//         // when – start both threads and wait for completion
//         t1.start();
//         t2.start();
//         t1.join();
//         t2.join();
//         // then – after both threads finish the list must be empty
//         Assertions.assertEquals(0, concurrentList.size(), "After concurrent adds and a clear, the list must be empty (no residual elements)");
//         Assertions.assertTrue(concurrentList.isEmpty(), "List should be empty");
//     }

    @Test
    void clearFollowedBySubsequentAdds() {
        // given – a populated list
        realList.add(1);
        realList.add(2);
        realList.add(3);
        Assertions.assertEquals(3, realList.size(), "Pre‑condition: list should contain three elements");
        // when – clear then add N new elements
        realList.clear();
        int N = 5;
        for (int i = 0; i < N; i++) {
            realList.add(i);
        }
        // then – size must equal N
        Assertions.assertEquals(N, realList.size(), "After clear and adding N elements, size should be N");
        // Verify that the elements are exactly the ones added after clear
        for (int i = 0; i < N; i++) {
            Assertions.assertEquals(i, realList.get(i));
        }
    }

//     @Test
//     void clearWhenInternalListIsNullThrowsNPE() {
//         // given – a ConcurrentList constructed with a null backing list
//         ConcurrentList<Integer> listWithNullBacking = new ConcurrentList<>(null);
//         // when / then – clear should propagate NullPointerException
//         Assertions.assertThrows(NullPointerException.class, listWithNullBacking::clear, "clear() should throw NullPointerException when backing list is null");
//     }

//     @Test
//     void clearOnUnmodifiableUnderlyingListThrowsUnsupportedOperationException() {
//         // given – an unmodifiable list wrapped by ConcurrentList
//         List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(1, 2, 3)));
//         ConcurrentList<Integer> wrapped = new ConcurrentList<>(unmodifiable);
//         // when / then – clear must forward the call and the underlying list throws
//         Assertions.assertThrows(UnsupportedOperationException.class, wrapped::clear, "clear() should propagate UnsupportedOperationException from an unmodifiable backing list");
//     }

//     @Test
//     void clearWhenUnderlyingListThrowsCustomRuntimeException() {
//         // given – a custom List implementation that throws on clear()
//         List<Integer> throwingList = new LocalThrowingList<>();
//         ConcurrentList<Integer> wrapped = new ConcurrentList<>(throwingList);
//         // when / then – the custom exception should propagate unchanged
//         Exception ex = Assertions.assertThrows(LocalCustomRuntimeException.class, wrapped::clear, "clear() should propagate the custom runtime exception from the backing list");
//         Assertions.assertEquals("clear failed", ex.getMessage());
//     }
}