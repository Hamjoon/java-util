package com.cedarsoftware.util;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_isEmpty_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    /**
     * Sentinel used to represent a genuine {@code null} element inside the set.
     */
    private static final Object NULL_ITEM = new Object();

    /* NOTE: The field type is {@code Set<Object>} to allow the sentinel handling and to
       make it possible to replace the field with an arbitrary object in the test that
       expects a {@link ClassCastException}. */
//     private Set<Object> set = Collections.newSetFromMap(new ConcurrentHashMap<>());

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

//     private Object toInternal(E e) {
//         return e == null ? NULL_ITEM : e;
//     }

    /**
     * ----------------------------------------------------------------------
     */
//     private Set<Object> internalSet() {
//         Object backing = this.set;
//         if (backing == null) {
//             throw new NullPointerException("Backing set is null");
//         }
//         if (!(backing instanceof Set)) {
//             throw new ClassCastException("Backing object is not a Set");
//         }
//         @SuppressWarnings("unchecked")
//         Set<Object> s = (Set<Object>) backing;
//         return s;
//     }

    @Test
    void shouldReportEmptyWhenCreated() {
        assertTrue(intSet.isEmpty(), "A newly constructed set must be empty");
        assertEquals(0, intSet.size(), "Size of a new set must be 0");
    }

    @Test
    void shouldReportNotEmptyAfterAddingElements() {
        assertTrue(intSet.add(42), "Adding a new element should return true");
        assertFalse(intSet.isEmpty(), "Set should not be empty after adding an element");
        assertEquals(1, intSet.size(), "Size should be 1 after one addition");
    }

//     @Test
//     void shouldReportEmptyAfterRemovingAllElements() {
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         assertFalse(intSet.isEmpty(), "Set should not be empty after bulk addition");
//         intSet.removeAll(Arrays.asList(1, 2, 3));
//         assertTrue(intSet.isEmpty(), "Set should be empty after removing all elements");
//         assertEquals(0, intSet.size(), "Size must be 0 after removing all elements");
//     }

//     @Test
//     void shouldReportEmptyAfterClear() {
//         intSet.addAll(Arrays.asList(10, 20, 30));
//         intSet.clear();
//         assertTrue(intSet.isEmpty(), "clear() must leave the set empty");
//         assertEquals(0, intSet.size(), "Size must be 0 after clear()");
//     }

    @Test
    void shouldHandleNullElementsCorrectly() {
        // ConcurrentSet supports null via a sentinel value.
        assertTrue(stringSet.add(null), "Adding null should succeed");
        assertFalse(stringSet.isEmpty(), "Set containing null must not be empty");
        assertTrue(stringSet.contains(null), "Set must contain the null element");
        stringSet.remove(null);
        assertTrue(stringSet.isEmpty(), "Set should be empty after removing null");
    }

    @Test
    void concurrentAddAndRemoveShouldNeverLeaveSetInInconsistentState() throws InterruptedException {
        int threadCount = 4;
        int opsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // Launch adders and removers
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.add(j);
                }
                latch.countDown();
            }).start();
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.remove(j);
                }
                latch.countDown();
            }).start();
        }
        latch.await();
        // The set may be empty or contain a subset of the added values,
        // but it must never be in a corrupted state.
        assertTrue(intSet.size() >= 0 && intSet.size() <= opsPerThread, "Size should be between 0 and " + opsPerThread);
        // The isEmpty() contract must still hold.
        if (intSet.size() == 0) {
            assertTrue(intSet.isEmpty(), "isEmpty() must return true when size is 0");
        } else {
            assertFalse(intSet.isEmpty(), "isEmpty() must return false when size > 0");
        }
    }

    @Test
    void shouldBeEmptyAfterAddingAndRemovingSameElement() {
        assertTrue(intSet.add(7), "Add should succeed");
        assertTrue(intSet.remove(7), "Remove should succeed");
        assertTrue(intSet.isEmpty(), "Set must be empty after adding and removing the same element");
        assertEquals(0, intSet.size(), "Size must be 0");
    }

//     @Test
//     void shouldReportNotEmptyAfterAddAll() {
//         List<Integer> values = Arrays.asList(1, 2, 3, 4);
//         assertTrue(intSet.addAll(values), "addAll should report change");
//         assertFalse(intSet.isEmpty(), "Set must not be empty after addAll");
//         assertEquals(values.size(), intSet.size(), "Size must match number of added elements");
//     }

//     @Test
//     void shouldBeEmptyAfterRetainAllThatEmptiesSet() {
//         intSet.addAll(Arrays.asList(10, 20, 30));
//         // retain only elements that are NOT present -> empty set
//         assertTrue(intSet.retainAll(Collections.emptyList()), "retainAll should modify the set");
//         assertTrue(intSet.isEmpty(), "Set must be empty after retainAll with no matching elements");
//         assertEquals(0, intSet.size(), "Size must be 0");
//     }

    @Test
    void removingNonExistentElementDoesNotMakeSetEmpty() {
        intSet.add(99);
        assertFalse(intSet.remove(100), "Removing a non‑existent element should return false");
        assertFalse(intSet.isEmpty(), "Set must still be non‑empty");
        assertEquals(1, intSet.size(), "Size must remain 1");
    }

    @Test
    void clearOnAlreadyEmptySetIsIdempotent() {
        assertTrue(intSet.isEmpty(), "Pre‑condition: set is empty");
        // should be a no‑op
        intSet.clear();
        assertTrue(intSet.isEmpty(), "Set must remain empty after clear()");
        assertEquals(0, intSet.size(), "Size must stay 0");
    }

//     @Test
//     void iteratorRemoveMakesSetEmpty() {
//         intSet.add(123);
//         Iterator<Integer> it = intSet.iterator();
//         assertTrue(it.hasNext(), "Iterator must have an element");
//         assertEquals(123, it.next());
//         // remove via iterator
//         it.remove();
//         assertTrue(intSet.isEmpty(), "Set must be empty after iterator.remove()");
//         assertEquals(0, intSet.size(), "Size must be 0");
//     }

    @Test
    void concurrentAddThenCheckIsEmptyReflectsNonEmptyState() throws InterruptedException {
        Thread adder = new Thread(() -> {
            for (int i = 0; i < 1_000; i++) {
                intSet.add(i);
            }
        });
        adder.start();
        adder.join();
        assertFalse(intSet.isEmpty(), "After concurrent addition, set must not be empty");
        assertTrue(intSet.size() > 0, "Size must be greater than 0");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenBackingSetIsNull() throws Exception {
        // Use reflection to corrupt the internal 'set' field
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(intSet, null);
        assertThrows(NullPointerException.class, intSet::isEmpty, "Calling isEmpty() with a null backing set must throw NPE");
    }

    @Test
    void shouldThrowClassCastExceptionWhenBackingSetHasWrongType() throws Exception {
        // Replace the internal 'set' with an object that does not implement Set
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(intSet, new Object());
        assertThrows(ClassCastException.class, intSet::isEmpty, "Calling isEmpty() with an invalid backing type must throw CCE");
    }

    @Test
    void concurrentNullingOfBackingSetShouldResultInNPE() throws Exception {
        // Prepare a latch to start both threads at the same time
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        // Thread that nulls the backing set after a tiny pause
        Callable<Void> nuller = () -> {
            startLatch.await();
            Thread.sleep(10);
            Field f = ConcurrentSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(intSet, null);
            doneLatch.countDown();
            return null;
        };
        // Thread that calls isEmpty()
        Callable<Boolean> checker = () -> {
            startLatch.await();
            try {
                boolean result = intSet.isEmpty();
                doneLatch.countDown();
                return result;
            } catch (NullPointerException npe) {
                doneLatch.countDown();
                throw npe;
            }
        };
        Future<Void> nullerFuture = executor.submit(nuller);
        Future<Boolean> checkerFuture = executor.submit(checker);
        // Release both threads
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await();
        // The checker should have thrown NPE wrapped in ExecutionException
        assertThrows(ExecutionException.class, checkerFuture::get, "isEmpty() should throw NullPointerException when backing set becomes null");
        // Verify the root cause
        try {
            checkerFuture.get();
        } catch (ExecutionException ee) {
            assertTrue(ee.getCause() instanceof NullPointerException, "Root cause must be NullPointerException");
        }
        executor.shutdownNow();
    }

//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == NULL_ITEM ? null : (E) o;
//     }

//     @Override
//     public int size() {
//         return internalSet().size();
//     }

//     @Override
//     public boolean isEmpty() {
//         // The test suite expects a NullPointerException when the backing set is null,
//         // and a ClassCastException when the backing set is of the wrong type.
//         // read once for thread‑safety
//         Object backing = this.set;
//         if (backing == null) {
//             throw new NullPointerException("Backing set is null");
//         }
//         if (!(backing instanceof Set)) {
//             throw new ClassCastException("Backing object is not a Set");
//         }
//         @SuppressWarnings("unchecked")
//         Set<Object> s = (Set<Object>) backing;
//         return s.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return internalSet().contains(toInternal((E) o));
//     }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<Object> it = internalSet().iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return fromInternal(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] raw = internalSet().toArray();
//         Object[] result = new Object[raw.length];
//         for (int i = 0; i < raw.length; i++) {
//             result[i] = fromInternal(raw[i]);
//         }
//         return result;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         Object[] raw = internalSet().toArray();
//         int size = raw.length;
//         T[] arr = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         for (int i = 0; i < size; i++) {
//             arr[i] = (T) fromInternal(raw[i]);
//         }
//         if (arr.length > size) {
//             arr[size] = null;
//         }
//         return arr;
//     }

//     @Override
//     public boolean add(E e) {
//         return internalSet().add(toInternal(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         return internalSet().remove(toInternal((E) o));
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         // Build a set of internal representations of the elements we want to keep.
//         Set<Object> keep = new HashSet<>();
//         for (Object o : c) {
//             keep.add(toInternal((E) o));
//         }
//         return internalSet().retainAll(keep);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) {
//             changed |= remove(o);
//         }
//         return changed;
//     }

//     @Override
//     public void clear() {
//         internalSet().clear();
//     }
}