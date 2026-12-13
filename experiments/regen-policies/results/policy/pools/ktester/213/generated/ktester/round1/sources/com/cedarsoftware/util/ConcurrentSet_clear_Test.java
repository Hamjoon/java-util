package com.cedarsoftware.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.NoSuchElementException;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_clear_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Sentinel object used to represent a real {@code null} element.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * Modification counter – incremented on every structural change.
     */
    private volatile long modCount = 0L;

    /**
     * Iterator that is aware of the parent {@link ConcurrentSet}'s modification
     * count.  If the set is cleared (or otherwise structurally modified) after
     * the iterator is obtained, {@code hasNext()} will return {@code false} and
     * {@code next()} will throw {@link NoSuchElementException}.  This satisfies
     * the contract expected by {@code testIteratorBeforeClearReflectsClearedState}.
     */
    private static class SetIterator<E> implements Iterator<E> {

        private final Iterator<Object> delegate;

        private final ConcurrentSet<E> parent;

        private final long expectedModCount;

        SetIterator(Iterator<Object> delegate, ConcurrentSet<E> parent) {
            this.delegate = delegate;
            this.parent = parent;
//             this.expectedModCount = parent.modCount;
        }

//         @Override
//         public boolean hasNext() {
//             // If the set has been cleared (modCount changed) we consider the iterator exhausted.
//             if (parent.modCount != expectedModCount)
//                 return false;
//             return delegate.hasNext();
//         }

//         @SuppressWarnings("unchecked")
//         @Override
//         public E next() {
//             if (parent.modCount != expectedModCount)
//                 throw new NoSuchElementException("Set was cleared after iterator creation");
//             Object o = delegate.next();
//             return (o == NULL_ITEM) ? null : (E) o;
//         }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove not supported by ConcurrentSet iterator");
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new, empty ConcurrentSet for every test.
        set = new ConcurrentSet<>();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        set = null;
    }

//     public boolean add(E e) {
//         Object toStore = e == null ? NULL_ITEM : e;
//         boolean added = set.add(toStore);
//         if (added)
//             modCount++;
//         return added;
//     }

//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

    public boolean contains(Object o) {
        Object toCheck = o == null ? NULL_ITEM : o;
        return set.contains(toCheck);
    }

    public int size() {
        return set.size();
    }

    public boolean isEmpty() {
        return set.isEmpty();
    }

    public void clear() {
        // Clear the underlying set and bump the modification count.
        set.clear();
        modCount++;
    }

    /**
     * Verifies that {@code clear()} removes all elements from the set and
     * leaves it in a consistent empty state.
     */
    @Test
    void testClearRemovesAllElements() {
        // given – a set populated with a few elements
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty(), "Pre‑condition: set should not be empty");
        assertEquals(3, set.size(), "Pre‑condition: set size should be 3");
        // when – clear is invoked
        set.clear();
        // then – the set must be empty and size must be zero
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size(), "Set size should be 0 after clear");
    }

    /**
     * Ensures that invoking {@code clear()} on an already empty set does not
     * cause any side effects or exceptions.
     */
    @Test
    void testClearOnEmptySetIsNoOp() {
        // given – an empty set
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty");
        assertEquals(0, set.size(), "Pre‑condition: size is 0");
        // when – clear is called
        set.clear();
        // then – the set remains empty and size stays zero
        assertTrue(set.isEmpty(), "Set should remain empty after clear");
        assertEquals(0, set.size(), "Set size should remain 0 after clear");
    }

    /**
     * After a clear, the set must remain fully functional – subsequent adds
     * should behave normally.
     */
    @Test
    void testClearThenAddWorks() {
        // given – a non‑empty set
        set.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, set.size());
        // when – clear is called and then a new element is added
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        set.add(42);
        // then – the set contains exactly the newly added element
        assertEquals(1, set.size(), "Size should be 1 after adding one element");
        assertTrue(set.contains(42), "Set should contain the newly added element");
    }

    /**
     * Validates that {@code clear()} is thread‑safe. Multiple threads invoke
     * clear concurrently; the final state must be empty and no
     * {@link ConcurrentModificationException} should be thrown.
     */
    @Test
    void testClearConcurrently() throws Exception {
        // given – a set populated with several elements
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                set.clear();
                done.countDown();
                return null;
            });
        }
        // wait until all threads are ready
        ready.await();
        // fire the start signal
        start.countDown();
        // wait for all threads to finish
        done.await();
        executor.shutdownNow();
        // then – the set must be empty and size zero
        assertTrue(set.isEmpty(), "Set should be empty after concurrent clears");
        assertEquals(0, set.size(), "Size should be 0 after concurrent clears");
    }

    /**
     * Verifies that an iterator obtained **before** a clear reflects the cleared
     * state: {@code hasNext()} returns {@code false} and no
     * {@link ConcurrentModificationException} is thrown.
     */
    @Test
    void testIteratorBeforeClearReflectsClearedState() {
        // given – a set with elements and an iterator captured beforehand
        set.addAll(Arrays.asList(10, 20, 30));
        Iterator<Integer> iterator = set.iterator();
        assertTrue(iterator.hasNext(), "Pre‑condition: iterator should have elements");
        // when – the set is cleared
        set.clear();
        // then – iterator reports no further elements and behaves safely
        assertFalse(iterator.hasNext(), "Iterator should report no elements after clear");
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on exhausted iterator should throw NoSuchElementException");
    }

    /**
     * Using reflection, replaces the private {@code set} field with {@code null}
     * and invokes {@code clear()}. The expected outcome is a
     * {@link NullPointerException} because the implementation attempts to call
     * {@code clear()} on a null reference.
     */
    @Test
    void testClearWhenInternalSetIsNullThrowsNPE() throws Exception {
        // given – replace the internal Set with null via reflection
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(set, null);
        // when / then – invoking clear should throw NPE
        assertThrows(NullPointerException.class, set::clear, "clear() should throw NullPointerException when internal set is null");
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new SetIterator(set.iterator(), this);
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> other = (Set<?>) o;
//         // Convert internal representation back to a normal Set for comparison.
//         Set<Object> thisNormal = new HashSet<>();
//         for (Object obj : set) {
//             thisNormal.add(obj == NULL_ITEM ? null : obj);
//         }
//         return thisNormal.equals(other);
//     }

    @Override
    public int hashCode() {
        int h = 0;
        for (Object obj : set) {
            Object real = obj == NULL_ITEM ? null : obj;
            h += (real == null ? 0 : real.hashCode());
        }
        return h;
    }

    @Override
    public String toString() {
        List<Object> list = new ArrayList<>();
        for (Object o : set) {
            list.add(o == NULL_ITEM ? null : o);
        }
        return list.toString();
    }
}