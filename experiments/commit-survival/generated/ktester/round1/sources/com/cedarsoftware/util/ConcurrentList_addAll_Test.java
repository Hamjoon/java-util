package com.cedarsoftware.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.util.concurrent.TimeUnit;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_Test {

    /**
     * The mock list that will be wrapped by {@link ConcurrentList}.
     */
//     @Mock
    private List<Integer> backingList;

    /**
     * The instance under test.
     */
    private ConcurrentList<Integer> concurrentList;

    /**
     * The wrapped list.
     */
//     final List<E> list;

    /**
     * The lock used to protect access to {@link #list}.
     */
//     private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * A collection that throws a RuntimeException when its iterator is used.
     */
    private static class FaultyCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new RuntimeException("iteration failure");
                }

                @Override
                public void remove() {
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ConcurrentList that delegates to the mocked backing list.
        concurrentList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
        reset(backingList);
    }

    @Test
    void addAll_ShouldReturnTrue_WhenBackingListReturnsTrue() {
        // GIVEN
        Collection<Integer> toAdd = Arrays.asList(1, 2, 3);
        when(backingList.addAll(toAdd)).thenReturn(true);
        // WHEN
        boolean result = concurrentList.addAll(toAdd);
        // THEN
        assertTrue(result, "addAll should return true when the backing list reports success");
        verify(backingList, times(1)).addAll(toAdd);
    }

    @Test
    void addAll_ShouldReturnFalse_WhenBackingListReturnsFalse() {
        // GIVEN
        Collection<Integer> toAdd = Collections.singletonList(42);
        when(backingList.addAll(toAdd)).thenReturn(false);
        // WHEN
        boolean result = concurrentList.addAll(toAdd);
        // THEN
        assertFalse(result, "addAll should return false when the backing list reports no change");
        verify(backingList, times(1)).addAll(toAdd);
    }

//     @Test
//     void addAll_ShouldPropagateCollectionArgumentExactly() {
//         // GIVEN
//         Collection<Integer> original = new ArrayList<>(Arrays.asList(5, 6, 7));
//         ArgumentCaptor<Collection<? extends Integer>> captor = ArgumentCaptor.forClass(Collection.class);
//         when(backingList.addAll(anyCollection())).thenReturn(true);
//         // WHEN
//         concurrentList.addAll(original);
//         // THEN
//         verify(backingList).addAll(captor.capture());
//         Collection<? extends Integer> captured = captor.getValue();
//         assertSame(original, captured, "The collection passed to addAll should be the original instance");
//     }

    @Test
    void addAll_ShouldThrowNullPointerException_WhenCollectionIsNull() {
        // GIVEN
        Collection<Integer> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> concurrentList.addAll(nullCollection), "addAll should throw NullPointerException when the supplied collection is null");
        verifyNoInteractions(backingList);
    }

    // Helper matcher for any collection (required because of generic type erasure)
    @SuppressWarnings("unchecked")
    private static <T> Collection<T> anyCollection() {
        return (Collection<T>) any();
    }

    @Test
    void addAll_EmptyCollectionOnEmptyList_ReturnsFalse() {
        List<String> realList = new ArrayList<>();
        ConcurrentList<String> cl = new ConcurrentList<>(realList);
        boolean result = cl.addAll(Collections.emptyList());
        assertFalse(result, "Adding an empty collection to an empty list should return false");
        assertTrue(realList.isEmpty(), "List should remain empty");
    }

    @Test
    void addAll_NonEmptyCollectionOnEmptyList_ReturnsTrue() {
        List<String> realList = new ArrayList<>();
        ConcurrentList<String> cl = new ConcurrentList<>(realList);
        Collection<String> toAdd = Arrays.asList("a", "b", "c");
        boolean result = cl.addAll(toAdd);
        assertTrue(result, "Adding a non‑empty collection to an empty list should return true");
        assertEquals(toAdd, realList, "All elements must be added");
    }

    @Test
    void addAll_SingleElementOnNonEmptyList_ReturnsTrue() {
        List<String> realList = new ArrayList<>(Arrays.asList("x"));
        ConcurrentList<String> cl = new ConcurrentList<>(realList);
        Collection<String> toAdd = Collections.singletonList("y");
        boolean result = cl.addAll(toAdd);
        assertTrue(result, "Adding a single element to a non‑empty list should return true");
        assertEquals(Arrays.asList("x", "y"), realList);
    }

    @Test
    void addAll_EmptyCollectionOnNonEmptyList_ReturnsFalse() {
        List<String> realList = new ArrayList<>(Arrays.asList("p", "q"));
        ConcurrentList<String> cl = new ConcurrentList<>(realList);
        boolean result = cl.addAll(Collections.emptyList());
        assertFalse(result, "Adding an empty collection to a non‑empty list should return false");
        assertEquals(Arrays.asList("p", "q"), realList, "List content must stay unchanged");
    }

    @Test
    void addAll_CollectionWithNulls_WhenUnderlyingListAllowsNulls_ReturnsTrue() {
        // ArrayList permits nulls
        List<String> realList = new ArrayList<>();
        ConcurrentList<String> cl = new ConcurrentList<>(realList);
        Collection<String> toAdd = Arrays.asList(null, null);
        boolean result = cl.addAll(toAdd);
        assertTrue(result, "Adding a collection containing nulls should return true");
        assertEquals(toAdd, realList);
    }

    @Test
    void addAll_SelfAdd_DuplicatesElementsAndReturnsTrue() {
        List<String> realList = new ArrayList<>(Arrays.asList("a", "b"));
        ConcurrentList<String> cl = new ConcurrentList<>(realList);
        // self‑addition
        boolean result = cl.addAll(cl);
        assertTrue(result, "Self‑add should return true");
        assertEquals(Arrays.asList("a", "b", "a", "b"), realList, "Elements should be duplicated after self‑add");
    }

    @Test
    void addAll_WithCheckedListAndWrongElementType_ThrowsClassCastException() {
        // Underlying list only accepts Integer
        List<Integer> checked = Collections.checkedList(new ArrayList<>(), Integer.class);
        ConcurrentList<Integer> cl = new ConcurrentList<>(checked);
        Collection<String> wrongType = Arrays.asList("a", "b");
        assertThrows(ClassCastException.class, () -> cl.addAll((Collection) wrongType), "Adding Strings to a checked List<Integer> must throw ClassCastException");
    }

    @Test
    void addAll_WithUnmodifiableList_ThrowsUnsupportedOperationException() {
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<Integer> cl = new ConcurrentList<>(unmodifiable);
        Collection<Integer> toAdd = Arrays.asList(1, 2);
        assertThrows(UnsupportedOperationException.class, () -> cl.addAll(toAdd), "Adding to an unmodifiable backing list must raise UnsupportedOperationException");
    }

    @Test
    void addAll_WithFaultyCollection_PropagatesRuntimeException() {
        List<Integer> realList = new ArrayList<>();
        ConcurrentList<Integer> cl = new ConcurrentList<>(realList);
        Collection<Integer> faulty = new FaultyCollection<>();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cl.addAll(faulty), "Exception thrown by the supplied collection must propagate");
        assertEquals("iteration failure", ex.getMessage());
    }

    @Test
    void addAll_WhenAnotherThreadHoldsReadLock_DoesNotDeadlockAndReturnsTrue() throws Exception {
        // Use a real ConcurrentList backed by an ArrayList.
        List<Integer> realList = new ArrayList<>();
        ConcurrentList<Integer> cl = new ConcurrentList<>(realList);
        // Simulate a read‑only operation that holds the read lock in another thread.
        CountDownLatch readLockAcquired = new CountDownLatch(1);
        CountDownLatch proceed = new CountDownLatch(1);
        Thread reader = new Thread(() -> {
            // size() acquires the read lock inside ConcurrentList
            cl.size();
            readLockAcquired.countDown();
            try {
                proceed.await();
            } catch (InterruptedException ignored) {
            }
        });
        reader.start();
        assertTrue(readLockAcquired.await(1, TimeUnit.SECONDS), "Reader thread should acquire read lock");
        // Now invoke addAll – it must acquire a write lock without deadlocking.
        boolean result = cl.addAll(Arrays.asList(10, 20));
        // Release the reader thread
        proceed.countDown();
        reader.join();
        assertTrue(result, "addAll should succeed even when another thread holds a read lock");
        assertEquals(Arrays.asList(10, 20), realList);
    }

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
//     public Iterator<E> iterator() {
//         // Return a snapshot iterator – the snapshot is taken under a read lock.
//         lock.readLock().lock();
//         try {
//             return new ArrayList<>(list).iterator();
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
//     public boolean containsAll(Collection<?> c) {
//         lock.readLock().lock();
//         try {
//             return list.containsAll(c);
//         } finally {
//             lock.readLock().unlock();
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
//     public List<E> subList(int fromIndex, int toIndex) {
//         lock.readLock().lock();
//         try {
//             // The underlying list may change concurrently; we return a snapshot.
//             return new ArrayList<>(list.subList(fromIndex, toIndex));
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean add(E e) {
//         lock.writeLock().lock();
//         try {
//             return list.add(e);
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
//         // Conform to List contract – null argument must cause NPE.
//         Objects.requireNonNull(c, "Collection to add cannot be null");
//         // Special case: self‑addition.  We must snapshot the current contents first
//         // to avoid an infinite loop and to duplicate the elements.
//         Collection<? extends E> source = c;
//         if (c == this) {
//             lock.readLock().lock();
//             try {
//                 source = new ArrayList<>(list);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }
//         // If the source collection is empty we can return false without acquiring the write lock.
//         if (source.isEmpty())
//             return false;
//         lock.writeLock().lock();
//         try {
//             boolean modified = false;
//             for (E e : source) {
//                 // Delegating to the underlying list's add method preserves its semantics
//                 // (e.g., ClassCastException, UnsupportedOperationException, etc.).
//                 list.add(e);
//                 modified = true;
//             }
//             return modified;
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         Objects.requireNonNull(c, "Collection to add cannot be null");
//         // Handle self‑addition similarly to addAll(Collection)
//         Collection<? extends E> source = c;
//         if (c == this) {
//             lock.readLock().lock();
//             try {
//                 source = new ArrayList<>(list);
//             } finally {
//                 lock.readLock().unlock();
//             }
//         }
//         if (source.isEmpty())
//             return false;
//         lock.writeLock().lock();
//         try {
//             boolean modified = false;
//             int curIdx = index;
//             for (E e : source) {
//                 list.add(curIdx++, e);
//                 modified = true;
//             }
//             return modified;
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
//         Objects.requireNonNull(c, "Collection cannot be null");
//         lock.writeLock().lock();
//         try {
//             return list.removeAll(c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Collection cannot be null");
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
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