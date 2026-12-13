package com.cedarsoftware.util;

import java.util.NoSuchElementException;
import java.util.Iterator;
import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentSet_clear_Test extends AbstractSet<E> {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Sentinel used to represent a {@code null} element inside the backing map.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * Modification counter – incremented on each {@code clear()} so that existing iterators become empty.
     */
    private final AtomicLong modCount = new AtomicLong();

//     @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates an empty, thread‑safe set.
        set = new ConcurrentSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in long test suites.
        set = null;
    }

//     @Test
//     @DisplayName("clear() on a populated set empties it")
//     void clearShouldEmptyPopulatedSet() {
//         // given – a set with several elements
//         set.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         // when – clear is invoked
//         set.clear();
//         // then – the set reports empty and size is zero
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size(), "Set size should be 0 after clear()");
//         // also verify that previously added elements are no longer present
//         assertFalse(set.contains(1), "Element 1 should not be present after clear()");
//         assertFalse(set.contains(5), "Element 5 should not be present after clear()");
//     }

//     @Test
//     @DisplayName("clear() on an already empty set leaves it empty")
//     void clearOnEmptySetIsNoOp() {
//         // given – an empty set (no actions needed)
//         // when – clear is invoked
//         set.clear();
//         // then – the set remains empty and size stays zero
//         assertTrue(set.isEmpty(), "Empty set should remain empty after clear()");
//         assertEquals(0, set.size(), "Size of empty set should stay 0 after clear()");
//     }

//     @Test
//     @DisplayName("clear() does not affect subsequent add operations")
//     void clearFollowedByAddWorksCorrectly() {
//         // given – populate and then clear the set
//         set.addAll(Arrays.asList(10, 20, 30));
//         set.clear();
//         // when – add new elements after clear
//         boolean added = set.add(42);
//         // duplicate, should return false
//         boolean addedAgain = set.add(42);
//         // then – set contains only the newly added element
//         assertTrue(added, "First add after clear should return true");
//         assertFalse(addedAgain, "Duplicate add after clear should return false");
//         assertEquals(1, set.size(), "Set should contain exactly one element after re‑adding");
//         assertTrue(set.contains(42), "Set should contain the element added after clear");
//     }

//     @Test
//     @DisplayName("clear() is idempotent – calling it twice on a non‑empty set")
//     void clearIdempotenceOnNonEmptySet() {
//         // given – a set with elements
//         set.addAll(Arrays.asList(7, 8, 9));
//         assertFalse(set.isEmpty(), "Precondition: set must be non‑empty");
//         // when – clear is called twice
//         set.clear();
//         // second invocation should be a no‑op
//         set.clear();
//         // then – the set remains empty and no exception is thrown
//         assertTrue(set.isEmpty(), "Set should be empty after first clear()");
//         assertEquals(0, set.size(), "Size should stay 0 after second clear()");
//     }

//     @Test
//     @DisplayName("post‑clear addition works normally")
//     void postClearAdditionBehaviour() {
//         // given – clear a populated set
//         set.addAll(Arrays.asList(100, 200));
//         set.clear();
//         // when – add several new elements
//         List<Integer> newElements = Arrays.asList(1, 2, 3, 4);
//         for (Integer i : newElements) {
//             assertTrue(set.add(i), "Adding new element should succeed");
//         }
//         // then – size and contents reflect only the newly added elements
//         assertEquals(newElements.size(), set.size(), "Size should match number of newly added elements");
//         assertFalse(set.isEmpty(), "Set should not be empty after adding elements");
//         for (Integer i : newElements) {
//             assertTrue(set.contains(i), "Set should contain element " + i);
//         }
//     }

//     @Test
//     @DisplayName("iterator obtained before clear() reports no elements after clear")
//     void iteratorBehaviorAfterClear() {
//         // given – populate the set and obtain an iterator
//         set.addAll(Arrays.asList(11, 22, 33));
//         Iterator<Integer> iterator = set.iterator();
//         // when – clear the set
//         set.clear();
//         // then – iterator should behave as if the set is empty
//         assertFalse(iterator.hasNext(), "Iterator should have no next element after clear()");
//         assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
//     }

//     @Test
//     @DisplayName("clear() while another thread adds elements does not throw")
//     void clearConcurrentWithAdditions() throws InterruptedException {
//         // given – a thread that continuously adds elements
//         final int elementsToAdd = 500;
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         AtomicInteger addedCount = new AtomicInteger(0);
//         Runnable adder = () -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < elementsToAdd; i++) {
//                     set.add(i);
//                     addedCount.incrementAndGet();
//                 }
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             }
//         };
//         Runnable clearer = () -> {
//             try {
//                 startLatch.await();
//                 set.clear();
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             }
//         };
//         // when – start both tasks concurrently
//         executor.submit(adder);
//         executor.submit(clearer);
//         // release both threads
//         startLatch.countDown();
//         executor.shutdown();
//         assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Threads did not finish in time");
//         // then – no exception was thrown, and the set remains usable
//         assertNotNull(set, "Set reference must still be valid");
//         // verify that we can still add after the race
//         assertTrue(set.add(9999), "Set should still accept new elements after concurrent clear");
//         assertTrue(set.contains(9999), "Newly added element must be present");
//     }

//     @Test
//     @DisplayName("clear() efficiently empties a large set")
//     void clearLargeSetHandling() {
//         // given – populate with 10,000 distinct integers
//         final int LARGE_COUNT = 10_000;
//         for (int i = 0; i < LARGE_COUNT; i++) {
//             set.add(i);
//         }
//         assertEquals(LARGE_COUNT, set.size(), "Precondition: set should contain 10,000 elements");
//         // when – clear is invoked
//         long start = System.nanoTime();
//         set.clear();
//         long durationNs = System.nanoTime() - start;
//         // then – the set is empty and operation completes quickly (arbitrary threshold)
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size(), "Size must be 0 after clear()");
//         // simple performance guard: clear should finish within 200 ms on typical CI hardware
//         assertTrue(TimeUnit.NANOSECONDS.toMillis(durationNs) < 200, "clear() should complete promptly even for large sets");
//     }

//     @Test
//     @DisplayName("clear() throws NullPointerException when internal set is null")
//     void clearWhenInternalSetIsNullThrowsNPE() throws Exception {
//         // given – use reflection to nullify the private 'set' field
//         Field internalSetField = ConcurrentSet.class.getDeclaredField("set");
//         internalSetField.setAccessible(true);
//         // force the internal delegate to be null
//         internalSetField.set(set, null);
//         // when / then – calling clear() should raise NPE
//         assertThrows(NullPointerException.class, set::clear, "Invoking clear() with a null internal set must throw NullPointerException");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(E e) {
//         Object key = (e == null) ? NULL_ITEM : e;
//         // Set.add returns true only if the element was not already present
//         return set.add(key);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             if (add(e))
//                 changed = true;
//         }
//         return changed;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        // Clear the backing set and bump the modification counter.
        // The iterator implementation checks this counter to become empty.
        set.clear();
        modCount.incrementAndGet();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(Object o) {
        Object key = (o == null) ? NULL_ITEM : o;
        return set.contains(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return set.size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return set.isEmpty();
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<E> iterator() {
//         final long expectedMod = modCount.get();
//         final Iterator<Object> backingIt = set.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 // If a clear happened after this iterator was created, report no elements.
//                 if (modCount.get() != expectedMod)
//                     return false;
//                 return backingIt.hasNext();
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public E next() {
//                 if (modCount.get() != expectedMod)
//                     throw new NoSuchElementException();
//                 Object obj = backingIt.next();
//                 return (obj == NULL_ITEM) ? null : (E) obj;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove not supported");
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(Object o) {
        Object key = (o == null) ? NULL_ITEM : o;
        return set.remove(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o))
                changed = true;
        }
        return changed;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean retainAll(Collection<?> c) {
//         // Build a set of the internal representation of the supplied collection.
//         Set<Object> keep = Collections.newSetFromMap(new ConcurrentHashMap<>());
//         for (Object o : c) {
//             keep.add(o == null ? NULL_ITEM : o);
//         }
//         return set.retainAll(keep);
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object[] toArray() {
        Object[] raw = set.toArray();
        for (int i = 0; i < raw.length; i++) {
            if (raw[i] == NULL_ITEM)
                raw[i] = null;
        }
        return raw;
    }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        Object[] raw = set.toArray();
        int size = raw.length;
        if (a.length < size)
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            Object v = raw[i];
            a[i] = (T) (v == NULL_ITEM ? null : v);
        }
        if (a.length > size)
            a[size] = null;
        return a;
    }
}