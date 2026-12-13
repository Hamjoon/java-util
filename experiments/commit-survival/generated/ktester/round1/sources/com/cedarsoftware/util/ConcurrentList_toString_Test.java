import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toString_Test {

    /**
     * Instance created with the default (empty) constructor
     */
//     private ConcurrentList<Integer> emptyList;

    /**
     * Instance created with the default constructor and populated with data
     */
//     private ConcurrentList<Integer> populatedList;

    /**
     * Instance created by wrapping a Mockito‑mocked List
     */
//     private ConcurrentList<String> mockWrappedList;

    /**
     * Mocked List that will be wrapped by {@link #mockWrappedList}
     */
    @Mock
    private List<String> mockList;

    class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

//     class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

//     class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

    /**
     * Simple class whose toString throws – used in a test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test – ensures test isolation.
//         emptyList = new ConcurrentList<>();
//         populatedList = new ConcurrentList<>();
        populatedList.add(1);
        populatedList.add(2);
        populatedList.add(3);
        // Configure the mock to return a predictable string.
        when(mockList.toString()).thenReturn("mocked-list-toString");
//         mockWrappedList = new ConcurrentList<>(mockList);
    }

    @Test
    void toString_EmptyList_ReturnsEmptyBrackets() {
        assertEquals("[]", emptyList.toString(), "toString() of an empty ConcurrentList should be \"[]\"");
    }

    @Test
    void toString_PopulatedList_ReturnsUnderlyingListRepresentation() {
        // The underlying ArrayList's toString format is "[1, 2, 3]"
        assertEquals("[1, 2, 3]", populatedList.toString(), "toString() should delegate to the wrapped list's toString");
    }

    @Test
    void toString_WrappedMockList_DelegatesToMock() {
        // Call toString on the ConcurrentList that wraps a mock.
        String result = mockWrappedList.toString();
        // Verify that the mock's toString was invoked exactly once.
        verify(mockList, times(1)).toString();
        // The result should be whatever the mock was configured to return.
        assertEquals("mocked-list-toString", result, "toString() should return the value supplied by the wrapped List's toString");
    }

//     @Test
//     void constructor_NullList_ThrowsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<>(null), "Constructor should reject a null backing list");
//         assertEquals("List cannot be null", ex.getMessage(), "Exception message should match the contract");
//     }

//     @Test
//     void toString_ListWithSingleNullElement_RepresentsNull() {
//         ConcurrentList<Integer> list = new ConcurrentList<>();
//         list.add(null);
//         assertEquals("[null]", list.toString(), "A list containing a single null element should be rendered as \"[null]\"");
//     }

//     @Test
//     void toString_ListWithDuplicateElements_PreservesOrderAndDuplicates() {
//         ConcurrentList<String> list = new ConcurrentList<>();
//         list.add("a");
//         list.add("a");
//         list.add("b");
//         assertEquals("[a, a, b]", list.toString(), "Duplicates must be preserved and order must reflect insertion order");
//     }

//     @Test
//     void toString_ElementToStringThrowsRuntimeException_PropagatesException() {
//         class BadToString {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("bad toString");
//             }
//         }
//         ConcurrentList<Object> list = new ConcurrentList<>();
//         list.add(new BadToString());
//         RuntimeException ex = assertThrows(RuntimeException.class, list::toString, "If an element's toString throws, the exception should propagate");
//         assertEquals("bad toString", ex.getMessage());
//     }

//     @Test
//     void toString_NullInternalBackingList_ThrowsNullPointerException() throws Exception {
//         // Build a normal instance first
//         ConcurrentList<Integer> list = new ConcurrentList<>();
//         list.add(42);
//         // Use reflection to set the private field 'list' to null
//         Field field = ConcurrentList.class.getDeclaredField("list");
//         field.setAccessible(true);
//         field.set(list, null);
//         // Now invoking toString should result in NPE because the supplier dereferences null
//         assertThrows(NullPointerException.class, list::toString, "When the internal backing list is null, toString() should throw NPE");
//     }

//     @Test
//     void toString_ReadOperationFailure_SupplierThrowsIllegalStateException() {
//         // Create a List implementation whose toString throws IllegalStateException
//         List<String> throwingList = new AbstractList<>() {
// 
//             @Override
//             public String get(int index) {
//                 return null;
//             }
// 
//             @Override
//             public int size() {
//                 return 0;
//             }
// 
//             @Override
//             public String toString() {
//                 throw new IllegalStateException("readOperation failure");
//             }
//         };
//         ConcurrentList<String> list = new ConcurrentList<>(throwingList);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, list::toString, "If the readOperation supplier throws, the exception should propagate");
//         assertEquals("readOperation failure", ex.getMessage());
//     }

//     @Test
//     void toString_ConcurrentAccess_NoExceptionsAndValidFormat() throws Exception {
//         final int THREAD_COUNT = 20;
//         final int OPERATIONS_PER_THREAD = 1000;
//         ConcurrentList<Integer> list = new ConcurrentList<>();
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
//         // Workers that mutate the list
//         Runnable mutator = () -> {
//             try {
//                 startLatch.await();
//                 Random rnd = new Random();
//                 for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
//                     int value = rnd.nextInt(100);
//                     if (rnd.nextBoolean()) {
//                         list.add(value);
//                     } else if (!list.isEmpty()) {
//                         int idx = rnd.nextInt(list.size());
//                         list.remove(idx);
//                     }
//                 }
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         // Workers that repeatedly call toString()
//         Runnable reader = () -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
//                     String s = list.toString();
//                     // Basic sanity check: must start with '[' and end with ']'
//                     assertTrue(s.startsWith("[") && s.endsWith("]"), "toString() should always produce a bracketed list representation");
//                 }
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         // Launch half mutators and half readers
//         for (int i = 0; i < (THREAD_COUNT / 2); i++) {
//             executor.submit(mutator);
//             executor.submit(reader);
//         }
//         // Start all threads simultaneously
//         startLatch.countDown();
//         // Wait for completion (with a generous timeout to avoid deadlocks)
//         assertTrue(doneLatch.await(10, TimeUnit.SECONDS), "All threads should finish without deadlock");
//         executor.shutdownNow();
//     }
}