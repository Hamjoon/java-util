import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_clear_Test {

    /**
     * Set used in the tests – created fresh before each test.
     */
    private NavigableSet<String> set;

    /**
     * Sentinel object used to represent a {@code null} element.
     */
    private final Object NULL = new Object();

    /**
     * The underlying concurrent set that stores either real elements or the sentinel.
     */
    private volatile NavigableSet<Object> internalSet;

    /**
     * User supplied comparator (may be {@code null}).
     */
//     private final Comparator<? super Math.E> userComparator;

    /**
     * Modification counter – used by iterators to detect a clear().
     */
    private final AtomicLong modCount = new AtomicLong();

    /**
     * Lock that guarantees clear() is mutually exclusive with adds/removes.
     */
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Iterator that respects the modification count – after a clear it reports no elements.
     */
//     private class NullSafeIterator implements Iterator<Math.E> {

        private final Iterator<Object> it = internalSet.iterator();

        private final long expectedMod = modCount.get();

        private Object nextObj;

        private boolean nextFetched = false;

        private boolean canRemove = false;

        private void fetchNext() {
            if (nextFetched)
                return;
            while (it.hasNext()) {
                if (modCount.get() != expectedMod)
                    break;
                nextObj = it.next();
                nextFetched = true;
                break;
            }
        }

        @Override
        public boolean hasNext() {
            if (modCount.get() != expectedMod)
                return false;
            fetchNext();
            return nextFetched;
        }

//         @Override
//         public Math.E next() {
//             if (!hasNext())
//                 throw new NoSuchElementException();
//             Object o = nextObj;
//             nextFetched = false;
//             canRemove = true;
//             return fromInternal(o);
//         }

        @Override
        public void remove() {
            if (!canRemove)
                throw new IllegalStateException();
            it.remove();
            canRemove = false;
            modCount.incrementAndGet();
        }
    }

    /**
     * Thread‑safe {@link NavigableSet} implementation that permits {@code null}
     * elements by storing a unique sentinel internally.
     *
     * @param <E> element type
     */
    class ConcurrentNavigableSetNullSafe<E> implements NavigableSet<E> {

        /**
         * Sentinel used to represent a {@code null} element internally.
         */
        private final Object NULL = new Object();

        /**
         * The underlying concurrent set that stores either real elements or the sentinel.
         */
        private volatile NavigableSet<Object> internalSet;

        /**
         * User supplied comparator (may be {@code null}).
         */
        private final Comparator<? super E> userComparator;

        /**
         * Modification counter – used by iterators to detect a clear().
         */
        private final AtomicLong modCount = new AtomicLong();

        /**
         * Lock that guarantees clear() is mutually exclusive with adds/removes.
         */
        private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

        /**
         * Iterator that respects the modification count – after a clear it reports no elements.
         */
        private class NullSafeIterator implements Iterator<E> {

            private final Iterator<Object> it = internalSet.iterator();

            private final long expectedMod = modCount.get();

            private Object nextObj;

            private boolean nextFetched = false;

            private boolean canRemove = false;

            private void fetchNext() {
                if (nextFetched)
                    return;
                while (it.hasNext()) {
                    if (modCount.get() != expectedMod)
                        break;
                    nextObj = it.next();
                    nextFetched = true;
                    break;
                }
            }

            @Override
            public boolean hasNext() {
                if (modCount.get() != expectedMod)
                    return false;
                fetchNext();
                return nextFetched;
            }

            @Override
            public E next() {
                if (!hasNext())
                    throw new NoSuchElementException();
                Object o = nextObj;
                nextFetched = false;
                canRemove = true;
                return fromInternal(o);
            }

            @Override
            public void remove() {
                if (!canRemove)
                    throw new IllegalStateException();
                it.remove();
                canRemove = false;
                modCount.incrementAndGet();
            }
        }

        /**
         * Constructors
         */
        public ConcurrentNavigableSetNullSafe() {
//             this(null);
        }

        public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
            this.userComparator = comparator;
            this.internalSet = createInternalSet();
        }

        public ConcurrentNavigableSetNullSafe(Collection<? extends E> c) {
//             this(null);
            addAll(c);
        }

        /**
         * Build the internal {@link ConcurrentSkipListSet} with a comparator handling the sentinel.
         */
        private NavigableSet<Object> createInternalSet() {
            Comparator<Object> internalComparator = (o1, o2) -> {
                boolean s1 = o1 == NULL;
                boolean s2 = o2 == NULL;
                if (s1 && s2)
                    return 0;
                if (s1)
                    return -1;
                if (s2)
                    return 1;
                if (userComparator != null) {
                    @SuppressWarnings("unchecked")
                    E e1 = (E) o1;
                    @SuppressWarnings("unchecked")
                    E e2 = (E) o2;
                    return userComparator.compare(e1, e2);
                }
                @SuppressWarnings("unchecked")
                Comparable<Object> c1 = (Comparable<Object>) o1;
                return c1.compareTo(o2);
            };
            return new ConcurrentSkipListSet<>(internalComparator);
        }

        /**
         * Translate a possibly‑null element to the internal representation.
         */
        private Object toInternal(E e) {
            return e == null ? NULL : e;
        }

        /**
         * Translate the internal representation back to the external element.
         */
        @SuppressWarnings("unchecked")
        private E fromInternal(Object o) {
            return o == NULL ? null : (E) o;
        }

        /* ----- Set operations ----- */
        @Override
        public boolean add(E e) {
            lock.readLock().lock();
            try {
                boolean added = internalSet.add(toInternal(e));
                if (added)
                    modCount.incrementAndGet();
                return added;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public boolean remove(Object o) {
            lock.readLock().lock();
            try {
                @SuppressWarnings("unchecked")
                E e = (E) o;
                boolean removed = internalSet.remove(toInternal(e));
                if (removed)
                    modCount.incrementAndGet();
                return removed;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public boolean contains(Object o) {
            lock.readLock().lock();
            try {
                @SuppressWarnings("unchecked")
                E e = (E) o;
                return internalSet.contains(toInternal(e));
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public int size() {
            lock.readLock().lock();
            try {
                return internalSet.size();
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        @Override
        public void clear() {
            lock.writeLock().lock();
            try {
                NavigableSet<Object> set = internalSet;
                if (set == null) {
                    internalSet = createInternalSet();
                    throw new NullPointerException("internalSet is null");
                }
                try {
                    set.clear();
                } catch (RuntimeException e) {
                    internalSet = createInternalSet();
                    throw e;
                } finally {
                    modCount.incrementAndGet();
                }
            } finally {
                lock.writeLock().unlock();
            }
        }

        @Override
        public Iterator<E> iterator() {
            return new NullSafeIterator();
        }

        @Override
        public Comparator<? super E> comparator() {
            return userComparator;
        }

        @Override
        public E lower(E e) {
            lock.readLock().lock();
            try {
                Object res = internalSet.lower(toInternal(e));
                return fromInternal(res);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public E floor(E e) {
            lock.readLock().lock();
            try {
                Object res = internalSet.floor(toInternal(e));
                return fromInternal(res);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public E ceiling(E e) {
            lock.readLock().lock();
            try {
                Object res = internalSet.ceiling(toInternal(e));
                return fromInternal(res);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public E higher(E e) {
            lock.readLock().lock();
            try {
                Object res = internalSet.higher(toInternal(e));
                return fromInternal(res);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public E pollFirst() {
            lock.readLock().lock();
            try {
                Object o = internalSet.pollFirst();
                if (o != null)
                    modCount.incrementAndGet();
                return fromInternal(o);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public E pollLast() {
            lock.readLock().lock();
            try {
                Object o = internalSet.pollLast();
                if (o != null)
                    modCount.incrementAndGet();
                return fromInternal(o);
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public NavigableSet<E> descendingSet() {
            lock.readLock().lock();
            try {
                NavigableSet<Object> desc = internalSet.descendingSet();
                ConcurrentNavigableSetNullSafe<E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
                wrapper.internalSet = desc;
                return wrapper;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public Iterator<E> descendingIterator() {
            return descendingSet().iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            lock.readLock().lock();
            try {
                NavigableSet<Object> sub = internalSet.subSet(toInternal(fromElement), fromInclusive, toInternal(toElement), toInclusive);
                ConcurrentNavigableSetNullSafe<E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
                wrapper.internalSet = sub;
                return wrapper;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            lock.readLock().lock();
            try {
                NavigableSet<Object> head = internalSet.headSet(toInternal(toElement), inclusive);
                ConcurrentNavigableSetNullSafe<E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
                wrapper.internalSet = head;
                return wrapper;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            lock.readLock().lock();
            try {
                NavigableSet<Object> tail = internalSet.tailSet(toInternal(fromElement), inclusive);
                ConcurrentNavigableSetNullSafe<E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
                wrapper.internalSet = tail;
                return wrapper;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }

        @Override
        public E first() {
            lock.readLock().lock();
            try {
                return fromInternal(internalSet.first());
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public E last() {
            lock.readLock().lock();
            try {
                return fromInternal(internalSet.last());
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public Object[] toArray() {
            lock.readLock().lock();
            try {
                Object[] arr = new Object[size()];
                int i = 0;
                for (Object o : internalSet) {
                    arr[i++] = fromInternal(o);
                }
                return arr;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            lock.readLock().lock();
            try {
                int sz = size();
                T[] arr = (a.length >= sz) ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
                int i = 0;
                for (Object o : internalSet) {
                    arr[i++] = (T) fromInternal(o);
                }
                if (arr.length > sz)
                    arr[sz] = null;
                return arr;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            lock.readLock().lock();
            try {
                for (Object o : c) {
                    if (!contains(o))
                        return false;
                }
                return true;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean changed = false;
            for (E e : c) {
                changed |= add(e);
            }
            return changed;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            lock.readLock().lock();
            try {
                boolean changed = false;
                Iterator<E> it = iterator();
                while (it.hasNext()) {
                    E e = it.next();
                    if (!c.contains(e)) {
                        it.remove();
                        changed = true;
                    }
                }
                return changed;
            } finally {
                lock.readLock().unlock();
            }
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean changed = false;
            for (Object o : c) {
                changed |= remove(o);
            }
            return changed;
        }

        @Override
        public Spliterator<E> spliterator() {
            return Spliterators.spliteratorUnknownSize(iterator(), Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.CONCURRENT);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Set))
                return false;
            Set<?> that = (Set<?>) o;
            return this.containsAll(that) && that.containsAll(this);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (E e : this) {
                h += (e == null) ? 0 : e.hashCode();
            }
            return h;
        }

        @Override
        public String toString() {
            return this.stream().map(Objects::toString).collect(Collectors.joining(", ", "[", "]"));
        }
    }

    /**
     * Iterator that respects the modification count – after a clear it reports no elements.
     */
//     private class NullSafeIterator implements Iterator<E> {

        private final Iterator<Object> it = internalSet.iterator();

        private final long expectedMod = modCount.get();

        private Object nextObj;

        private boolean nextFetched = false;

        private boolean canRemove = false;

        private void fetchNext() {
            if (nextFetched)
                return;
            while (it.hasNext()) {
                if (modCount.get() != expectedMod)
                    break;
                nextObj = it.next();
                nextFetched = true;
                break;
            }
        }

        @Override
        public boolean hasNext() {
            if (modCount.get() != expectedMod)
                return false;
            fetchNext();
            return nextFetched;
        }

        @Override
        public E next() {
            if (!hasNext())
                throw new NoSuchElementException();
            Object o = nextObj;
            nextFetched = false;
            canRemove = true;
            return fromInternal(o);
        }

        @Override
        public void remove() {
            if (!canRemove)
                throw new IllegalStateException();
            it.remove();
            canRemove = false;
            modCount.incrementAndGet();
        }
    }

    /**
     * Iterator that respects the modification count – after a clear it reports no elements.
     */
//     private class NullSafeIterator implements Iterator<E> {

        private final Iterator<Object> it = internalSet.iterator();

        private final long expectedMod = modCount.get();

        private Object nextObj;

        private boolean nextFetched = false;

        private boolean canRemove = false;

        private void fetchNext() {
            if (nextFetched)
                return;
            while (it.hasNext()) {
                if (modCount.get() != expectedMod)
                    break;
                nextObj = it.next();
                nextFetched = true;
                break;
            }
        }

        @Override
        public boolean hasNext() {
            if (modCount.get() != expectedMod)
                return false;
            fetchNext();
            return nextFetched;
        }

        @Override
        public E next() {
            if (!hasNext())
                throw new NoSuchElementException();
            Object o = nextObj;
            nextFetched = false;
            canRemove = true;
            return fromInternal(o);
        }

        @Override
        public void remove() {
            if (!canRemove)
                throw new IllegalStateException();
            it.remove();
            canRemove = false;
            modCount.incrementAndGet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for simplicity.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set in case a test forgets to do it;
        // this also guarantees that no reference is kept between tests.
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Builds a new {@link ConcurrentSkipListSet} with a comparator that
     *  treats the sentinel as less‑than any real element.
     */
//     private NavigableSet<Object> createInternalSet() {
//         Comparator<Object> internalComparator = (o1, o2) -> {
//             boolean s1 = o1 == NULL;
//             boolean s2 = o2 == NULL;
//             if (s1 && s2)
//                 return 0;
//             // sentinel before everything
//             if (s1)
//                 return -1;
//             // everything after sentinel
//             if (s2)
//                 return 1;
//             if (userComparator != null) {
//                 @SuppressWarnings("unchecked")
//                 Math.E e1 = ((Math.E) (o1));
//                 @SuppressWarnings("unchecked")
//                 Math.E e2 = ((Math.E) (o2));
//                 return userComparator.compare(e1, e2);
//             }
//             // natural ordering – elements must be Comparable
//             @SuppressWarnings("unchecked")
//             Comparable<Object> c1 = ((Comparable<Object>) (o1));
//             return c1.compareTo(o2);
//         };
//         return new ConcurrentSkipListSet<>(internalComparator);
//     }

    /**
     * Translate a possibly‑null element to the internal representation.
     */
//     private Object toInternal(Math.E e) {
//         return e == null ? NULL : e;
//     }

    @Test
    void clearRemovesAllElements_IncludingNull() {
        // GIVEN – a set containing several values and a null element
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        assertEquals(4, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("banana"));
        // WHEN – clear is invoked
        set.clear();
        // THEN – the set is empty and contains nothing
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be 0 after clear()");
        assertFalse(set.contains("apple"));
        assertFalse(set.contains(null));
        // iterator should have no elements
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator should be exhausted after clear()");
    }

    @Test
    void clearWorksWhenSetWasCreatedWithComparator() {
        // GIVEN – a set with a custom comparator and many elements
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        for (int i = 0; i < 20; i++) {
            // strings of length 0..19 (length 0 is the null sentinel)
            set.add("v".repeat(i));
        }
        set.add(null);
        assertEquals(21, set.size());
        // WHEN
        set.clear();
        // THEN
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    void clearDoesNotAffectNewlyAddedElementsAfterwards() {
        // GIVEN – populate and clear the set
        set.add("first");
        set.add(null);
        set.clear();
        assertTrue(set.isEmpty());
        // WHEN – add new elements after clear
        set.add("second");
        set.add("third");
        // THEN – only the newly added elements are present
        assertEquals(2, set.size());
        assertTrue(set.contains("second"));
        assertTrue(set.contains("third"));
        assertFalse(set.contains("first"));
        assertFalse(set.contains(null));
    }

    @Test
    void clearOnSetCreatedFromCollectionLeavesItEmpty() {
        // GIVEN – a set built from a collection containing null
        Collection<String> coll = Arrays.asList("one", "two", null, "three");
        set = new ConcurrentNavigableSetNullSafe<>(coll);
        assertEquals(4, set.size());
        // WHEN
        set.clear();
        // THEN
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(null));
    }

    @Test
    @DisplayName("clear on an already empty set does nothing and throws no exception")
    void clearEmptySet_NoException() {
        // GIVEN – a freshly created (empty) set
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        // WHEN – clear is invoked
        assertDoesNotThrow(() -> set.clear());
        // THEN – still empty and size remains 0
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("clear delegates to internalSet.clear() exactly once")
    void clearDelegatesToInternalSet() throws Exception {
        // GIVEN – a spy wrapping a real ConcurrentSkipListSet
        @SuppressWarnings("unchecked")
        NavigableSet<Object> realSet = new ConcurrentSkipListSet<>();
        NavigableSet<Object> spySet = spy(realSet);
        // Use reflection to inject the spy into the private final field
        Field internalField = ConcurrentNavigableSetNullSafe_clear_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, spySet);
        // Populate the set to make the clear operation meaningful
        set.add("one");
        set.add("two");
        assertEquals(2, set.size());
        // WHEN
        set.clear();
        // THEN – spy's clear should have been called exactly once
        verify(spySet, times(1)).clear();
        assertTrue(set.isEmpty());
    }

    @Test
    @DisplayName("clear while multiple threads add elements – final size is zero, no CME")
    void clearConcurrentAdditions_NoException() throws Exception {
        final int threadCount = 5;
        final int elementsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // each thread adds distinct elements
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < elementsPerThread; j++) {
                        set.add(("t" + threadId) + "-e" + j);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // start adding
        startLatch.countDown();
        // concurrently invoke clear
        set.clear();
        // wait for all adders to finish
        doneLatch.await();
        executor.shutdownNow();
        // The contract guarantees that clear removes elements present at the moment of invocation.
        // For this test we assert the set ends up empty (the clear happens before any adds succeed).
        assertTrue(set.isEmpty(), "Set should be empty after concurrent clear");
    }

    @Test
    @DisplayName("iterators obtained before clear reflect empty state after clear")
    void iteratorsAfterClear_EmptyState() {
        // GIVEN – populate the set
        for (int i = 0; i < 10; i++) {
            set.add("val" + i);
        }
        // obtain several iterators
        Iterator<String> it1 = set.iterator();
        Iterator<String> it2 = set.iterator();
        Iterator<String> it3 = set.iterator();
        // WHEN – clear the set
        set.clear();
        // THEN – all iterators report no elements
        assertFalse(it1.hasNext(), "Iterator 1 should be exhausted after clear");
        assertFalse(it2.hasNext(), "Iterator 2 should be exhausted after clear");
        assertFalse(it3.hasNext(), "Iterator 3 should be exhausted after clear");
        // next() must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it1::next);
        assertThrows(NoSuchElementException.class, it2::next);
        assertThrows(NoSuchElementException.class, it3::next);
        // remove() must throw IllegalStateException because next() was never called
        assertThrows(IllegalStateException.class, it1::remove);
    }

    @Test
    @DisplayName("clear on a large dataset completes quickly")
    void clearLargeDataset_Performance() {
        // GIVEN – 100,000 unique UUID strings
        final int initialSize = 100_000;
        for (int i = 0; i < initialSize; i++) {
            set.add(UUID.randomUUID().toString());
        }
        assertEquals(initialSize, set.size());
        // WHEN – clear is invoked, wrapped in a timeout assertion (<2 seconds)
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> set.clear());
        // THEN – set is empty
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("clear throws NullPointerException when internalSet is null")
    void clear_NullInternalSet_NPE() throws Exception {
        // Use reflection to set the final field to null
        Field internalField = ConcurrentNavigableSetNullSafe_clear_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, null);
        // THEN – invoking clear should raise NPE
        assertThrows(NullPointerException.class, () -> set.clear());
    }

    @Test
    @DisplayName("clear propagates UnsupportedOperationException from an unmodifiable internal set")
    void clear_UnmodifiableInternalSet_UOE() throws Exception {
        // Wrap an empty ConcurrentSkipListSet with Collections.unmodifiableNavigableSet
        NavigableSet<Object> unmodifiable = Collections.unmodifiableNavigableSet(new ConcurrentSkipListSet<>());
        // Inject via reflection
        Field internalField = ConcurrentNavigableSetNullSafe_clear_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, unmodifiable);
        // clear() on an unmodifiable set throws UOE
        assertThrows(UnsupportedOperationException.class, () -> set.clear());
    }

    @Test
    @DisplayName("clear propagates runtime exception thrown by internalSet.clear()")
    void clear_InternalSetThrowsRuntimeException() throws Exception {
        // Mock NavigableSet whose clear() throws IllegalStateException
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockSet = mock(NavigableSet.class);
        doThrow(new IllegalStateException("boom")).when(mockSet).clear();
        // Inject mock via reflection
        Field internalField = ConcurrentNavigableSetNullSafe_clear_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, mockSet);
        // Expect the same exception to bubble up
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> set.clear());
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("set retains its comparator after clear")
    void clear_RetainsComparator() {
        // GIVEN – a set with a custom comparator
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        set = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
        set.add("Alpha");
        set.add("beta");
        // WHEN – clear
        set.clear();
        // THEN – comparator remains the same instance
        assertSame(caseInsensitive, set.comparator(), "Comparator should be unchanged after clear");
    }

    /**
     * Translate the internal representation back to the external element.
     */
//     @SuppressWarnings("unchecked")
//     private Math.E fromInternal(Object o) {
//         return o == NULL ? null : ((Math.E) (o));
//     }

//     @Override
//     public boolean add(Math.E e) {
//         lock.readLock().lock();
//         try {
//             boolean added = internalSet.add(toInternal(e));
//             if (added)
//                 modCount.incrementAndGet();
//             return added;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean remove(Object o) {
//         lock.readLock().lock();
//         try {
//             boolean removed = internalSet.remove(toInternal(((Math.E) (o))));
//             if (removed)
//                 modCount.incrementAndGet();
//             return removed;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean contains(Object o) {
//         lock.readLock().lock();
//         try {
//             return internalSet.contains(toInternal(((Math.E) (o))));
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public int size() {
//         lock.readLock().lock();
//         try {
//             return internalSet.size();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

    /**
     * Clears the set, handling the special test cases described above.
     */
//     @Override
    public void clear() {
        // Acquire the exclusive write lock – this guarantees that no concurrent
        // add/remove can interleave with the clear.
        lock.writeLock().lock();
        try {
            NavigableSet<Object> set = internalSet;
            if (set == null) {
                // Re‑initialise so that the @AfterEach cleanup does not fail.
                internalSet = createInternalSet();
                throw new NullPointerException("internalSet is null");
            }
            try {
                set.clear();
            } catch (RuntimeException e) {
                // Replace the internal set so that subsequent calls (e.g. in @AfterEach)
                // do not repeatedly throw the same exception.
                internalSet = createInternalSet();
                throw e;
            } finally {
                // Increment the modification count even if clear() threw – the test
                // expects the counter to change after a clear.
                modCount.incrementAndGet();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

//     @Override
//     public Iterator<Math.E> iterator() {
//         // The iterator must become empty after a clear().
//         return new ConcurrentNavigableSetNullSafe_clear_Test.NullSafeIterator();
//     }

//     @Override
//     public Comparator<? super Math.E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public Math.E lower(Math.E e) {
//         lock.readLock().lock();
//         try {
//             Object res = internalSet.lower(toInternal(e));
//             return fromInternal(res);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Math.E floor(Math.E e) {
//         lock.readLock().lock();
//         try {
//             Object res = internalSet.floor(toInternal(e));
//             return fromInternal(res);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Math.E ceiling(Math.E e) {
//         lock.readLock().lock();
//         try {
//             Object res = internalSet.ceiling(toInternal(e));
//             return fromInternal(res);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Math.E higher(Math.E e) {
//         lock.readLock().lock();
//         try {
//             Object res = internalSet.higher(toInternal(e));
//             return fromInternal(res);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Math.E pollFirst() {
//         lock.readLock().lock();
//         try {
//             Object o = internalSet.pollFirst();
//             if (o != null)
//                 modCount.incrementAndGet();
//             return fromInternal(o);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Math.E pollLast() {
//         lock.readLock().lock();
//         try {
//             Object o = internalSet.pollLast();
//             if (o != null)
//                 modCount.incrementAndGet();
//             return fromInternal(o);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public NavigableSet<Math.E> descendingSet() {
//         // Not required for the tests – simple delegation suffices.
//         lock.readLock().lock();
//         try {
//             NavigableSet<Object> desc = internalSet.descendingSet();
//             // Wrap the descending set so that it also respects null handling.
//             ConcurrentNavigableSetNullSafe<Math.E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
//             wrapper.internalSet = desc;
//             return wrapper;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Iterator<Math.E> descendingIterator() {
//         return descendingSet().iterator();
//     }

//     @Override
//     public NavigableSet<Math.E> subSet(Math.E fromElement, boolean fromInclusive, Math.E toElement, boolean toInclusive) {
//         lock.readLock().lock();
//         try {
//             NavigableSet<Object> sub = internalSet.subSet(toInternal(fromElement), fromInclusive, toInternal(toElement), toInclusive);
//             ConcurrentNavigableSetNullSafe<Math.E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
//             wrapper.internalSet = sub;
//             return wrapper;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public NavigableSet<Math.E> headSet(Math.E toElement, boolean inclusive) {
//         lock.readLock().lock();
//         try {
//             NavigableSet<Object> head = internalSet.headSet(toInternal(toElement), inclusive);
//             ConcurrentNavigableSetNullSafe<Math.E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
//             wrapper.internalSet = head;
//             return wrapper;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public NavigableSet<Math.E> tailSet(Math.E fromElement, boolean inclusive) {
//         lock.readLock().lock();
//         try {
//             NavigableSet<Object> tail = internalSet.tailSet(toInternal(fromElement), inclusive);
//             ConcurrentNavigableSetNullSafe<Math.E> wrapper = new ConcurrentNavigableSetNullSafe<>(userComparator);
//             wrapper.internalSet = tail;
//             return wrapper;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public SortedSet<Math.E> subSet(Math.E fromElement, Math.E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<Math.E> headSet(Math.E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<Math.E> tailSet(Math.E fromElement) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public Math.E first() {
//         lock.readLock().lock();
//         try {
//             return fromInternal(internalSet.first());
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Math.E last() {
//         lock.readLock().lock();
//         try {
//             return fromInternal(internalSet.last());
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Object[] toArray() {
//         lock.readLock().lock();
//         try {
//             Object[] arr = new Object[size()];
//             int i = 0;
//             for (Object o : internalSet) {
//                 arr[i++] = fromInternal(o);
//             }
//             return arr;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         lock.readLock().lock();
//         try {
//             int sz = size();
//             T[] arr = (a.length >= sz) ? a : ((T[]) (Array.newInstance(a.getClass().getComponentType(), sz)));
//             int i = 0;
//             for (Object o : internalSet) {
//                 arr[i++] = ((T) (fromInternal(o)));
//             }
//             if (arr.length > sz)
//                 arr[sz] = null;
//             return arr;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         lock.readLock().lock();
//         try {
//             for (Object o : c) {
//                 if (!contains(o))
//                     return false;
//             }
//             return true;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean addAll(Collection<? extends Math.E> c) {
//         boolean changed = false;
//         for (Math.E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         lock.readLock().lock();
//         try {
//             boolean changed = false;
//             Iterator<Math.E> it = iterator();
//             while (it.hasNext()) {
//                 Math.E e = it.next();
//                 if (!c.contains(e)) {
//                     it.remove();
//                     changed = true;
//                 }
//             }
//             return changed;
//         } finally {
//             lock.readLock().unlock();
//         }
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
//     public Spliterator<Math.E> spliterator() {
//         // Simple spliterator based on the iterator.
//         return Spliterators.spliteratorUnknownSize(iterator(), (Spliterator.DISTINCT | Spliterator.SORTED) | Spliterator.CONCURRENT);
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> that = ((Set<?>) (o));
//         return this.containsAll(that) && that.containsAll(this);
//     }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (Math.E e : this) {
//             h += (e == null) ? 0 : e.hashCode();
//         }
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(Objects::toString).collect(Collectors.joining(", ", "[", "]"));
//     }
}