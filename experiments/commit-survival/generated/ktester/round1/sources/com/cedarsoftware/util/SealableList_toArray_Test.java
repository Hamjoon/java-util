import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SealableList_toArray_Test {

//     private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    class ConcurrentList<E> extends AbstractList<E> {

        private final List<E> delegate = new ArrayList<>();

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
            // Use iterator to copy elements – this will trigger CME if the list changes during iteration
            List<E> copy = new ArrayList<>();
            for (E e : this) {
                copy.add(e);
            }
            return copy.toArray();
        }
    }

    /**
     * Simple concurrent list implementation used for a few tests.
     */
//     class ConcurrentList<E> extends AbstractList<E> {

        private final List<E> delegate = new ArrayList<>();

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
            // Use iterator to copy elements – this will trigger CME if the list changes during iteration
            List<E> copy = new ArrayList<>();
            for (E e : this) {
                copy.add(e);
            }
            return copy.toArray();
        }
    }

    /**
     * Simple mutable list implementation used only for a few tests.
     */
    class SimpleConcurrentList<E> extends AbstractList<E> {

        private final List<E> delegate = new ArrayList<>();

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
            // Use iterator to copy elements – this will trigger CME if the list changes during iteration
            List<E> copy = new ArrayList<>();
            for (E e : this) {
                copy.add(e);
            }
            return copy.toArray();
        }
    }

//     class ConcurrentList<E> extends AbstractList<E> {

        private final List<E> delegate = new ArrayList<>();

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
            // Use iterator to copy elements – this will trigger CME if the list changes during iteration
            List<E> copy = new ArrayList<>();
            for (E e : this) {
                copy.add(e);
            }
            return copy.toArray();
        }
    }

    // Use iterator to copy elements – this will trigger CME if the list changes during iteration
    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // Use the constructor that accepts a backing collection so we can control the initial contents
//         list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(1);
        list.add(2);
        list.add(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern consistent
        list = null;
    }

    /**
     * Supplies test data for the parameterised {@code testToArrayParameterized} method.
     * Each entry contains:
     *   - a description (used only for readability)
     *   - a pre‑populated backing list
     *   - the expected Object[] result from {@code toArray()}
     */
    private static Stream<Arguments> toArrayProvider() {
        return Stream.of(Arguments.of("Empty list", Collections.emptyList(), new Object[0]), Arguments.of("Single element list", Collections.singletonList("alpha"), new Object[] { "alpha" }), Arguments.of("Multiple elements list", Arrays.asList("first", "second", "third"), new Object[] { "first", "second", "third" }), Arguments.of("List containing null elements", Arrays.asList(null, "value", null), new Object[] { null, "value", null }), Arguments.of("List with heterogeneous types", Arrays.asList(42, "answer", true, 3.14), new Object[] { 42, "answer", true, 3.14 }));
    }

    @Test
    void testToArrayReturnsCorrectElements() {
        Object[] array = list.toArray();
        // Verify size
        Assertions.assertEquals(3, array.length, "Array length should match list size");
        // Verify order and values
        Assertions.assertEquals(1, array[0]);
        Assertions.assertEquals(2, array[1]);
        Assertions.assertEquals(3, array[2]);
        // Changing the returned array must not affect the list
        array[0] = 99;
        Assertions.assertEquals(1, list.get(0), "Modifying the returned array must not modify the list");
    }

//     @Test
//     void testToArrayOnEmptyList() {
//         // Create an empty SealableList
//         SealableList<String> empty = new SealableList<>(new ArrayList<>(), () -> false);
//         Object[] array = empty.toArray();
//         Assertions.assertNotNull(array, "Returned array must not be null");
//         Assertions.assertEquals(0, array.length, "Array length should be zero for an empty list");
//     }

    @Test
    void testToArrayWhenSealed() {
        // Seal the list
        sealedState = true;
        // toArray should still be permitted – it does not modify the list
        Object[] array = list.toArray();
        Assertions.assertEquals(3, array.length);
        Assertions.assertEquals(1, array[0]);
        Assertions.assertEquals(2, array[1]);
        Assertions.assertEquals(3, array[2]);
    }

    @Test
    void testToArrayReflectsLaterMutations() {
        // Initial snapshot
        Object[] snapshot = list.toArray();
        Assertions.assertEquals(3, snapshot.length);
        // Mutate the list (still unsealed)
        list.add(4);
        Object[] afterAdd = list.toArray();
        Assertions.assertEquals(4, afterAdd.length);
        Assertions.assertEquals(4, afterAdd[3]);
        // Remove an element
        list.remove(Integer.valueOf(2));
        Object[] afterRemove = list.toArray();
        Assertions.assertEquals(3, afterRemove.length);
        // The remaining elements should be 1,3,4 in order
        Assertions.assertArrayEquals(new Object[] { 1, 3, 4 }, afterRemove);
    }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("toArrayProvider")
//     void testToArrayParameterized(String description, List<?> backing, Object[] expected) {
//         // Build a SealableList with the supplied backing collection
//         @SuppressWarnings("unchecked")
//         SealableList<Object> sl = new SealableList<>(((List<Object>) (new ArrayList<>(backing))), () -> false);
//         Object[] result = sl.toArray();
//         Assertions.assertArrayEquals(expected, result, () -> ("toArray() result for \"" + description) + "\" does not match expected");
//     }

//     @Test
//     void testReturnedArrayIsIndependentCopy() throws Exception {
//         // Obtain the internal backing list via reflection
//         Field listField = SealableList.class.getDeclaredField("list");
//         listField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<Integer> internalList = (List<Integer>) listField.get(list);
//         // Capture the internal array reference (ArrayList's toArray returns a new array each call,
//         // so we call it once and compare references)
//         Object[] internalArray = internalList.toArray();
//         // Call SealableList.toArray()
//         Object[] returned = list.toArray();
//         // The returned array must be a different instance
//         Assertions.assertNotSame(internalArray, returned, "toArray() should return a new array instance, not the internal array reference");
//         // Mutating the returned array must not affect the SealableList
//         returned[0] = 999;
//         Assertions.assertEquals(1, list.get(0), "Modifying the returned array must not modify the SealableList");
//     }

//     @Test
//     void testToArrayWithNullUnderlyingListThrowsNPE() throws Exception {
//         // Construct a normal SealableList then replace its internal 'list' with null via reflection
//         SealableList<String> sl = new SealableList<>(new ArrayList<>(), () -> false);
//         Field listField = SealableList.class.getDeclaredField("list");
//         listField.setAccessible(true);
//         // force null backing list
//         listField.set(sl, null);
//         Assertions.assertThrows(NullPointerException.class, sl::toArray, "Calling toArray() when the internal list is null should throw NullPointerException");
//     }

//     @Test
//     void testToArrayPropagatesRuntimeExceptionFromDelegate() {
//         // Custom delegate that throws a RuntimeException from toArray()
//         List<Object> exploding = new AbstractList<>() {
// 
//             @Override
//             public Object get(int index) {
//                 return null;
//             }
// 
//             @Override
//             public int size() {
//                 return 1;
//             }
// 
//             @Override
//             public Object[] toArray() {
//                 throw new RuntimeException("forced");
//             }
//         };
//         SealableList<Object> sl = new SealableList<>(exploding, () -> false);
//         RuntimeException ex = Assertions.assertThrows(RuntimeException.class, sl::toArray, "RuntimeException from the delegate's toArray() must be propagated unchanged");
//         Assertions.assertEquals("forced", ex.getMessage());
//     }

//     @Test
//     void testToArrayDetectsConcurrentModification() throws Exception {
//         // A list whose toArray() iterates via an iterator, exposing concurrent‑modification detection.
//         class ConcurrentList<E> extends AbstractList<E> {
// 
//             private final List<E> delegate = new ArrayList<>();
// 
//             @Override
//             public E get(int index) {
//                 return delegate.get(index);
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
// 
//             @Override
//             public boolean add(E e) {
//                 return delegate.add(e);
//             }
// 
//             @Override
//             public Object[] toArray() {
//                 // Use iterator to copy elements – this will trigger CME if the list changes during iteration
//                 List<E> copy = new ArrayList<>();
//                 for (E e : this) {
//                     copy.add(e);
//                 }
//                 return copy.toArray();
//             }
//         }
//         ConcurrentList<Integer> cl = new ConcurrentList<>();
//         cl.add(1);
//         cl.add(2);
//         cl.add(3);
//         SealableList<Integer> sl = new SealableList<>(cl, () -> false);
//         // Arrange a concurrent modification: start toArray in a separate thread and modify the list shortly after.
//         ExecutorService exec = Executors.newSingleThreadExecutor();
//         CountDownLatch startIteration = new CountDownLatch(1);
//         // Wrap the iterator to signal when iteration begins
//         List<Integer> proxy = new AbstractList<>() {
// 
//             @Override
//             public Integer get(int index) {
//                 return cl.get(index);
//             }
// 
//             @Override
//             public int size() {
//                 return cl.size();
//             }
// 
//             @Override
//             public Iterator<Integer> iterator() {
//                 Iterator<Integer> it = cl.iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         boolean hn = it.hasNext();
//                         if (hn) {
//                             startIteration.countDown();
//                         }
//                         return hn;
//                     }
// 
//                     @Override
//                     public Integer next() {
//                         return it.next();
//                     }
//                 };
//             }
//         };
//         // Replace the internal list with the proxy that notifies us when iteration starts
//         Field listField = SealableList.class.getDeclaredField("list");
//         listField.setAccessible(true);
//         listField.set(sl, proxy);
//         Future<Object[]> future = exec.submit(sl::toArray);
//         // Wait until iteration has begun, then modify the underlying list
//         Assertions.assertTrue(startIteration.await(1, TimeUnit.SECONDS), "Iterator did not start in time");
//         // structural modification during iteration
//         cl.add(99);
//         // Expect a CME wrapped in ExecutionException
//         ExecutionException ee = Assertions.assertThrows(ExecutionException.class, future::get, "Concurrent modification should cause ExecutionException wrapping CME");
//         Assertions.assertTrue(ee.getCause() instanceof ConcurrentModificationException, "Root cause must be ConcurrentModificationException");
//         exec.shutdownNow();
//     }
}