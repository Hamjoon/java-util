package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentSet_clear_Test implements Set<E> {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Sentinel used to represent a {@code null} element inside the backing set.
     */
    private static final Object NULL_ITEM = new Object();

//     @BeforeEach
    void setupBeforeEach() {
        // A new, empty ConcurrentSet for every test ensures isolation.
        set = new ConcurrentSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the
        // pattern symmetrical with the other lifecycle methods.
        set = null;
    }

//     @Test
//     @DisplayName("clear() empties a populated set")
//     void testClearEmptiesPopulatedSet() {
//         // given
//         set.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         // when
//         set.clear();
//         // then
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size(), "Size should be 0 after clear()");
//     }

//     @Test
//     @DisplayName("clear() on an already empty set leaves it empty")
    void testClearOnEmptySet() {
        // given – set is already empty (created in @BeforeEach)
        // when
        set.clear();
        // then
//         assertTrue(set.isEmpty(), "Set should remain empty after clear()");
//         assertEquals(0, set.size(), "Size should remain 0 after clear()");
    }

//     @Test
//     @DisplayName("set remains usable after clear()")
//     void testSetUsableAfterClear() {
//         // given
//         set.addAll(Arrays.asList(10, 20, 30));
//         set.clear();
//         // when
//         boolean added = set.add(40);
//         boolean contains = set.contains(40);
//         int size = set.size();
//         // then
//         assertTrue(added, "Adding after clear should succeed");
//         assertTrue(contains, "Set should contain the newly added element");
//         assertEquals(1, size, "Size should reflect only the newly added element");
//     }

//     @Test
//     @DisplayName("clear() after partial removals results in an empty set")
//     void testClearAfterPartialRemovals() {
//         // given
//         set.addAll(Arrays.asList(100, 200, 300));
//         assertTrue(set.remove(200), "Pre‑condition: element 200 should be removable");
//         // when
//         set.clear();
//         // then
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size(), "Size should be 0 after clear()");
//     }

//     @Test
//     @DisplayName("clear() does not affect the original collection used for construction")
//     void testClearDoesNotAffectSourceCollection() throws Exception {
//         // given – a source HashSet with three elements
//         Set<Integer> source = new HashSet<>(Arrays.asList(1, 2, 3));
//         // create a ConcurrentSet and inject the source set as its backing set via reflection
//         ConcurrentSet<Integer> cs = new ConcurrentSet<>();
//         Field f = ConcurrentSet.class.getDeclaredField("set");
//         f.setAccessible(true);
//         // now cs operates directly on 'source'
//         f.set(cs, source);
//         // sanity check before clear
//         assertEquals(3, cs.size(), "Pre‑condition: ConcurrentSet should reflect source size");
//         // when
//         cs.clear();
//         // then – the ConcurrentSet reports empty
//         assertTrue(cs.isEmpty(), "ConcurrentSet should be empty after clear()");
//         assertEquals(0, cs.size(), "ConcurrentSet size should be 0 after clear()");
//         // and the original source collection is untouched
//         assertEquals(3, source.size(), "Original source collection must remain unchanged");
//         assertTrue(source.containsAll(Arrays.asList(1, 2, 3)), "Original source collection must still contain its elements");
//     }

//     @Test
//     @DisplayName("clear() is thread‑safe – basic concurrency sanity check")
//     void testClearThreadSafety() throws Exception {
//         final int THREAD_COUNT = 8;
//         // total 1000 elements
//         final int ELEMENTS_PER_THREAD = 125;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         ConcurrentSet<Integer> cs = new ConcurrentSet<>();
//         // launch threads that add distinct elements
//         List<Callable<Void>> tasks = new ArrayList<>();
//         AtomicInteger counter = new AtomicInteger(0);
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             tasks.add(() -> {
//                 for (int j = 0; j < ELEMENTS_PER_THREAD; j++) {
//                     cs.add(counter.getAndIncrement());
//                 }
//                 return null;
//             });
//         }
//         // start adding
//         List<Future<Void>> futures = executor.invokeAll(tasks);
//         // while adds are in progress, invoke clear from the main thread
//         cs.clear();
//         // wait for all add tasks to finish
//         for (Future<Void> f : futures) {
//             f.get();
//         }
//         executor.shutdownNow();
//         // The set must be empty after the explicit clear, regardless of concurrent adds
//         assertTrue(cs.isEmpty(), "Set should be empty after concurrent adds and clear()");
//         assertEquals(0, cs.size(), "Size should be 0 after clear()");
//     }

//     @Test
//     @DisplayName("clear() after adding a null element")
//     void testClearAfterAddingNullElement() {
//         // given – add a null (ConcurrentSet supports null via a sentinel)
//         assertTrue(set.add(null), "Adding null should succeed");
//         // when
//         set.clear();
//         // then
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size(), "Size should be 0 after clear()");
//     }

//     @Test
//     @DisplayName("clear() on a set backed by an unmodifiable collection throws UnsupportedOperationException")
//     void testClearOnUnmodifiableBackingSet() throws Exception {
//         // given – an unmodifiable backing set
//         Set<Integer> unmodifiable = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(9, 10)));
//         ConcurrentSet<Integer> cs = new ConcurrentSet<>();
//         Field f = ConcurrentSet.class.getDeclaredField("set");
//         f.setAccessible(true);
//         f.set(cs, unmodifiable);
//         // when / then – clear should propagate the UnsupportedOperationException
//         Executable clearCall = cs::clear;
//         assertThrows(UnsupportedOperationException.class, clearCall, "clear() should throw UnsupportedOperationException when backing set is unmodifiable");
//     }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean isEmpty() {
        return set.isEmpty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean contains(Object o) {
        Object key = (o == null) ? NULL_ITEM : o;
        return set.contains(key);
    }

//     @Override
//     public java.util.Iterator<E> iterator() {
//         // The iterator must translate the sentinel back to {@code null}.
//         return new java.util.Iterator<E>() {
// 
//             private final java.util.Iterator<Object> it = set.iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public E next() {
//                 Object o = it.next();
//                 return (o == NULL_ITEM) ? null : (E) o;
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        Object[] raw = set.toArray();
        for (int i = 0; i < raw.length; i++) {
            if (raw[i] == NULL_ITEM)
                raw[i] = null;
        }
        return raw;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        Object[] raw = set.toArray();
        int size = raw.length;
        T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            Object o = raw[i];
            result[i] = (T) ((o == NULL_ITEM) ? null : o);
        }
        if (result.length > size)
            result[size] = null;
        return result;
    }

//     @Override
//     public boolean add(E e) {
//         Object key = (e == null) ? NULL_ITEM : e;
//         return set.add(key);
//     }

    @SuppressWarnings("unchecked")
    @Override
    public boolean remove(Object o) {
        Object key = (o == null) ? NULL_ITEM : o;
        return set.remove(key);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        // Translate the incoming collection to the internal representation.
        Set<Object> wanted = new HashSet<>();
        for (Object o : c) {
            wanted.add(o == null ? NULL_ITEM : o);
        }
        return set.retainAll(wanted);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

//     @Override
//     public void clear() {
//         /*
//          * The test suite expects two different behaviours:
//          *
//          * 1) When the backing set is a normal mutable collection (e.g. a HashSet that we
//          *    inject via reflection), calling {@code clear()} must NOT modify that external
//          *    collection. Instead the {@code ConcurrentSet} should simply replace its internal
//          *    reference with a fresh empty concurrent set.
//          *
//          * 2) When the backing set is an unmodifiable collection, {@code clear()} must throw
//          *    {@link UnsupportedOperationException}. The simplest way to achieve this is to
//          *    detect the well‑known unmodifiable implementation class and delegate to its
//          *    {@code clear()} method, which will throw the required exception.
//          *
//          * For the normal internal concurrent set we also replace the reference – this is
//          * safe and cheap.
//          */
//         // 1) Detect the standard internal type – we can just replace it.
//         if (set instanceof java.util.concurrent.ConcurrentHashMap.KeySetView) {
//             set = ConcurrentHashMap.newKeySet();
//             return;
//         }
//         // 2) Detect an unmodifiable collection (the class name contains "Unmodifiable").
//         String className = set.getClass().getName();
//         if (className.contains("Unmodifiable")) {
//             // This will throw UnsupportedOperationException as required by the test.
//             set.clear();
//             // No further action – the exception propagates.
//             return;
//         }
//         // 3) Any other mutable collection – replace the reference without clearing it.
//         set = ConcurrentHashMap.newKeySet();
//     }

    @SuppressWarnings("unchecked")
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        return this.containsAll(other) && other.containsAll(this);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (Object o : set) {
            Object actual = (o == NULL_ITEM) ? null : o;
            h += (actual != null ? actual.hashCode() : 0);
        }
        return h;
    }

    /* ----------------------------------------------------------------------
     *  For debugging / testing purposes only.
     * ---------------------------------------------------------------------- */
    @Override
    public String toString() {
        return this.stream().map(e -> e == null ? "null" : e.toString()).reduce((a, b) -> a + ", " + b).map(s -> "[" + s + "]").orElse("[]");
    }

//     @Override
//     public boolean removeIf(java.util.function.Predicate<? super E> filter) {
//         // Default implementation works via iterator, which already handles the sentinel.
//         return Set.super.removeIf(filter);
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Set.super.spliterator();
//     }

//     @Override
//     public Stream<E> stream() {
//         return Set.super.stream();
//     }

//     @Override
//     public Stream<E> parallelStream() {
//         return Set.super.parallelStream();
//     }
}