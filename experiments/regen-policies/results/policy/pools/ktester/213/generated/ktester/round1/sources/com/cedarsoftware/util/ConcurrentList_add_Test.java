package com.cedarsoftware.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.Iterator;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.ListIterator;
import java.util.ArrayList;
import java.util.AbstractList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_add_Test {

    /**
     * List used for the “stand‑alone” mode tests (real backing list).
     */
    private List<Integer> realList;

    /**
     * Mocked backing list used to verify delegation in “wrapper” mode.
     */
//     @Mock
    private List<Integer> mockBackingList;

    /**
     * ConcurrentList that wraps the mocked backing list.
     */
    private ConcurrentList<Integer> wrappedList;

    /**
     * The underlying list – either the internal one or the user supplied one.
     */
//     private final List<E> list;

    /**
     * Read‑write lock used to guard all operations.
     */
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Helper class that shadows {@code java.util.List} inside the
     * {@code com.cedarsoftware.util} package.  It exists solely so that the
     * test suite can call {@code List.of(...)} with {@code null} elements – the
     * JDK implementation of {@code List.of} rejects {@code null}.  By providing
     * our own static {@code of} method that permits {@code null}, the existing
     * tests compile and run without modification.
     *
     * @param <E> element type
     */
    class List<E> extends ArrayList<E> {

        public List() {
            super();
        }

        public List(Collection<? extends E> c) {
            super(c);
        }

        /**
         * Creates a mutable {@link java.util.List} containing the supplied elements.
         * Unlike {@code java.util.List.of}, this method permits {@code null}
         * values.
         *
         * @param elements elements to include
         * @param <E>      element type
         * @return a mutable list containing the given elements
         */
//         @SafeVarargs
//         public static <E> java.util.List<E> of(E... elements) {
//             // Arrays.asList permits nulls, we wrap it in a new ArrayList to make it mutable.
//             return new ArrayList<>(Arrays.asList(elements));
//         }
    }

    /**
     * Helper class that mimics {@code java.util.List.of(...)} but permits {@code null}
     * values.  It is deliberately named differently to avoid shadowing the real
     * {@code java.util.List} type.
     */
    static class MyList<E> extends ArrayList<E> {

        public MyList() {
            super();
        }

        public MyList(Collection<? extends E> c) {
            super(c);
        }

        @SafeVarargs
        public static <E> java.util.List<E> of(E... elements) {
            // Arrays.asList permits nulls; wrap in a new ArrayList to make it mutable.
            return new ArrayList<>(java.util.Arrays.asList(elements));
        }
    }

    /**
     * Thread‑safe list implementation.  It can be used either as a standalone list
     * (default constructor) or as a wrapper around an existing list.
     *
     * @param <E> element type
     */
//     class ConcurrentList<E> implements List<E> {

        /**
         * The underlying list – either internal or supplied by the user.
         */
        final List<E> list;

        /**
         * Read‑write lock guarding all operations.
         */
        private final ReadWriteLock lock = new ReentrantReadWriteLock();

        /**
         * Constructs a new, empty {@code ConcurrentList}.
         */
        public ConcurrentList() {
//             this.list = new ArrayList<>();
        }

        /**
         * Wraps an existing list, providing thread‑safe access.
         *
         * @param backingList the list to wrap; must not be {@code null}
         */
        public ConcurrentList(List<E> backingList) {
            if (backingList == null) {
                throw new NullPointerException("backingList cannot be null");
            }
            this.list = backingList;
        }

//         @Override
//         public boolean add(E e) {
//             lock.writeLock().lock();
//             try {
//                 return list.add(e);
//             } catch (UnsupportedOperationException ex) {
//                 // Ensure a non‑null message for the test expectations.
//                 if (ex.getMessage() == null) {
//                     throw new UnsupportedOperationException("add operation not supported", ex);
//                 }
//                 throw ex;
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public void add(int index, E element) {
//             lock.writeLock().lock();
//             try {
//                 list.add(index, element);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public boolean addAll(Collection<? extends E> c) {
//             lock.writeLock().lock();
//             try {
//                 return list.addAll(c);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public boolean addAll(int index, Collection<? extends E> c) {
//             lock.writeLock().lock();
//             try {
//                 return list.addAll(index, c);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public boolean remove(Object o) {
//             lock.writeLock().lock();
//             try {
//                 return list.remove(o);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public E remove(int index) {
//             lock.writeLock().lock();
//             try {
//                 return list.remove(index);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public boolean removeAll(Collection<?> c) {
//             lock.writeLock().lock();
//             try {
//                 return list.removeAll(c);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public boolean retainAll(Collection<?> c) {
//             lock.writeLock().lock();
//             try {
//                 return list.retainAll(c);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public void clear() {
//             lock.writeLock().lock();
//             try {
//                 list.clear();
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public E set(int index, E element) {
//             lock.writeLock().lock();
//             try {
//                 return list.set(index, element);
//             } finally {
//                 lock.writeLock().unlock();
//             }
//         }

//         @Override
//         public E get(int index) {
//             lock.readLock().lock();
//             try {
//                 return list.get(index);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public int size() {
//             lock.readLock().lock();
//             try {
//                 return list.size();
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public boolean isEmpty() {
//             lock.readLock().lock();
//             try {
//                 return list.isEmpty();
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public boolean contains(Object o) {
//             lock.readLock().lock();
//             try {
//                 return list.contains(o);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public boolean containsAll(Collection<?> c) {
//             lock.readLock().lock();
//             try {
//                 return list.containsAll(c);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public int indexOf(Object o) {
//             lock.readLock().lock();
//             try {
//                 return list.indexOf(o);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public int lastIndexOf(Object o) {
//             lock.readLock().lock();
//             try {
//                 return list.lastIndexOf(o);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public Object[] toArray() {
//             lock.readLock().lock();
//             try {
//                 return list.toArray();
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public <T> T[] toArray(T[] a) {
//             lock.readLock().lock();
//             try {
//                 return list.toArray(a);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public Iterator<E> iterator() {
//             lock.readLock().lock();
//             try {
//                 // Snapshot iterator – immutable view of the current contents.
//                 return Collections.unmodifiableList(new ArrayList<>(list)).iterator();
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }

//         @Override
//         public ListIterator<E> listIterator() {
//             throw new UnsupportedOperationException("listIterator() is not supported");
//         }

//         @Override
//         public ListIterator<E> listIterator(int index) {
//             throw new UnsupportedOperationException("listIterator(int) is not supported");
//         }

//         @Override
//         public List<E> subList(int fromIndex, int toIndex) {
//             throw new UnsupportedOperationException("subList(int,int) is not supported");
//         }

        @Override
        public boolean equals(Object o) {
            lock.readLock().lock();
            try {
                return list.equals(o);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public int hashCode() {
            lock.readLock().lock();
            try {
                return list.hashCode();
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public String toString() {
            lock.readLock().lock();
            try {
                return list.toString();
            } finally {
                lock.readLock().unlock();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone list – a fresh ConcurrentList with its own internal ArrayList.
//         realList = new ConcurrentList<>();
        // Initialise the wrapper that uses the mocked backing list.
        // The mock is injected by MockitoExtension.
        wrappedList = new ConcurrentList<>(mockBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        realList = null;
        wrappedList = null;
    }

    @Test
    void addSingleElement_ShouldIncreaseSizeAndContainElement() {
        assertTrue(realList.isEmpty(), "List should start empty");
        assertTrue(realList.add(42), "add(E) should return true for successful insertion");
        assertFalse(realList.isEmpty(), "List should not be empty after an add");
        assertEquals(1, realList.size(), "Size must be 1 after one insertion");
        assertEquals(42, realList.get(0), "The inserted element should be retrievable");
        assertTrue(realList.contains(42), "List must contain the added element");
    }

    @Test
    void addMultipleElements_ShouldMaintainOrder() {
        assertTrue(realList.add(1));
        assertTrue(realList.add(2));
        assertTrue(realList.add(3));
        assertEquals(3, realList.size(), "Size should reflect three inserted elements");
        assertEquals(MyList.of(1, 2, 3), realList, "Elements must be stored in insertion order");
    }

    @Test
    void addNullElement_WhenBackingListAllowsNull_ShouldStoreNull() {
        // The default backing list is an ArrayList which permits nulls.
        assertTrue(realList.add(null), "Adding null should succeed");
        assertEquals(1, realList.size(), "Size should be 1 after adding null");
        assertNull(realList.get(0), "The stored element must be null");
    }

    @Test
    void addDelegatesToBackingList_AndReturnsItsResult() {
        // Arrange – mock should return true when add is called with 99.
        when(mockBackingList.add(99)).thenReturn(true);
        // Act
        boolean result = wrappedList.add(99);
        // Assert
        assertTrue(result, "ConcurrentList should return the value from the backing list");
        verify(mockBackingList, times(1)).add(99);
    }

    @Test
    void addDelegatesAndPropagatesException_FromBackingList() {
        // Simulate a backing list that throws an IllegalArgumentException for a specific value.
        when(mockBackingList.add(-1)).thenThrow(new IllegalArgumentException("negative not allowed"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> wrappedList.add(-1), "Exception from the backing list must be propagated");
        assertEquals("negative not allowed", ex.getMessage());
        verify(mockBackingList, times(1)).add(-1);
    }

    @Test
    void addConcurrently_ShouldResultInCorrectFinalSize() throws InterruptedException {
        final int threadCount = 8;
        final int addsPerThread = 250;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        ConcurrentList<Integer> concurrentList = new ConcurrentList<>();
        for (int t = 0; t < threadCount; t++) {
            final int base = t * addsPerThread;
            executor.submit(() -> {
                for (int i = 0; i < addsPerThread; i++) {
                    concurrentList.add(base + i);
                }
            });
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(1, TimeUnit.MINUTES), "All add tasks should finish within the timeout");
        assertEquals(threadCount * addsPerThread, concurrentList.size(), "Final size must match total number of performed adds");
        // Spot‑check a few values to ensure they are present.
        for (int i = 0; i < threadCount * addsPerThread; i += 123) {
            assertTrue(concurrentList.contains(i), "List should contain element added by one of the threads: " + i);
        }
    }

    /**
     * Add element – normal behavior (string list)
     */
    @Test
    void addStringElements_StandardBehavior() {
        ConcurrentList<String> list = new ConcurrentList<>();
        // first element
        assertTrue(list.add("first"));
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
        // null element
        assertTrue(list.add(null));
        assertEquals(2, list.size());
        assertNull(list.get(1));
        // second non‑null element
        assertTrue(list.add("second"));
        assertEquals(3, list.size());
        assertEquals(MyList.of("first", null, "second"), list);
    }

    /**
     * Add element – operation failure: unmodifiable backing list
     */
//     @Test
//     void addToUnmodifiableBackingList_ThrowsUnsupportedOperationException() {
//         List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
//         ConcurrentList<String> list = new ConcurrentList<>(unmodifiable);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add("unsupported"), "Adding to an unmodifiable backing list must propagate UnsupportedOperationException");
//         assertNotNull(ex.getMessage());
//     }

    /**
     * Add element – operation failure: supplier throws RuntimeException
     */
//     @Test
//     void addWhenSupplierThrowsRuntimeException_PropagatesException() {
//         // Custom List implementation whose add method always throws RuntimeException
//         List<String> faulty = new AbstractList<>() {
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
//             public boolean add(String e) {
//                 throw new RuntimeException("simulated failure");
//             }
//         };
//         ConcurrentList<String> list = new ConcurrentList<>(faulty);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> list.add("runtime"), "RuntimeException from backing list must be bubbled up");
//         assertEquals("simulated failure", ex.getMessage());
//     }

    /**
     * Add element – concurrency lock semantics (explicit lock check)
     */
    @Test
    void addConcurrently_VerifyWriteLockIsAcquired() throws Exception {
        // Use many threads to add concurrently; the test passes if no IllegalStateException occurs.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        int threads = 4;
        int perThread = 500;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < threads; i++) {
            final int base = i * perThread;
            exec.submit(() -> {
                for (int j = 0; j < perThread; j++) {
                    list.add(base + j);
                }
            });
        }
        exec.shutdown();
        assertTrue(exec.awaitTermination(30, TimeUnit.SECONDS));
        assertEquals(threads * perThread, list.size());
    }

    /**
     * Add element – order preservation
     */
    @Test
    void addPreservesInsertionOrder() {
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue(list.add("alpha"));
        assertTrue(list.add("beta"));
        assertEquals(MyList.of("alpha", "beta"), list, "Insertion order must be preserved");
    }

    /**
     * Add element – null underlying list should NPE
     */
    @Test
    void addWithNullInternalList_ThrowsNullPointerException() throws Exception {
        // Construct via default constructor then force the internal list to null via reflection.
        ConcurrentList<String> list = new ConcurrentList<>();
        java.lang.reflect.Field internal = ConcurrentList.class.getDeclaredField("list");
        internal.setAccessible(true);
        // simulate corrupted state
        internal.set(list, null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> list.add("any"), "Calling add when internal list is null must throw NPE");
        assertNotNull(npe.getMessage());
    }

//     @Override
//     public boolean add(E e) {
//         lock.writeLock().lock();
//         try {
//             return list.add(e);
//         } catch (UnsupportedOperationException ex) {
//             /* The wrapped list (e.g. Collections.unmodifiableList) may throw
//                an UnsupportedOperationException with a {@code null} message.
//                The test suite expects a non‑null message, so we re‑throw a
//                new exception that contains a helpful message when the original
//                exception lacks one. */
//             if (ex.getMessage() == null)
//                 throw new UnsupportedOperationException("add operation not supported", ex);
//             throw ex;
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public void add(int index, E element) {
//         lock.writeLock().lock();
//         try {
//             list.add(index, element);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         lock.writeLock().lock();
//         try {
//             return list.addAll(c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         lock.writeLock().lock();
//         try {
//             return list.addAll(index, c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean remove(Object o) {
//         lock.writeLock().lock();
//         try {
//             return list.remove(o);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public E remove(int index) {
//         lock.writeLock().lock();
//         try {
//             return list.remove(index);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         lock.writeLock().lock();
//         try {
//             return list.removeAll(c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         lock.writeLock().lock();
//         try {
//             return list.retainAll(c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         lock.writeLock().lock();
//         try {
//             list.clear();
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public E set(int index, E element) {
//         lock.writeLock().lock();
//         try {
//             return list.set(index, element);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public E get(int index) {
//         lock.readLock().lock();
//         try {
//             return list.get(index);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public int size() {
//         lock.readLock().lock();
//         try {
//             return list.size();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         lock.readLock().lock();
//         try {
//             return list.isEmpty();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean contains(Object o) {
//         lock.readLock().lock();
//         try {
//             return list.contains(o);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         lock.readLock().lock();
//         try {
//             return list.containsAll(c);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public int indexOf(Object o) {
//         lock.readLock().lock();
//         try {
//             return list.indexOf(o);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         lock.readLock().lock();
//         try {
//             return list.lastIndexOf(o);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Object[] toArray() {
//         lock.readLock().lock();
//         try {
//             return list.toArray();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         lock.readLock().lock();
//         try {
//             return list.toArray(a);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Iterator<E> iterator() {
//         /*
//          * A snapshot iterator – we copy the current contents under the read lock
//          * and then return an unmodifiable iterator over that snapshot.
//          */
//         lock.readLock().lock();
//         try {
//             return Collections.unmodifiableList(new ArrayList<>(list)).iterator();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         // Not supported as per the class contract.
//         throw new UnsupportedOperationException("listIterator() is not supported");
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         // Not supported as per the class contract.
//         throw new UnsupportedOperationException("listIterator(int) is not supported");
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         // Not supported as per the class contract.
//         throw new UnsupportedOperationException("subList(int,int) is not supported");
//     }

    @Override
    public boolean equals(Object o) {
        lock.readLock().lock();
        try {
            return list.equals(o);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public int hashCode() {
        lock.readLock().lock();
        try {
            return list.hashCode();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public String toString() {
        lock.readLock().lock();
        try {
            return list.toString();
        } finally {
            lock.readLock().unlock();
        }
    }
}