import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.NavigableMap;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollLastEntry_Test {

    /**
     * Instance under test
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * The underlying map – may be any {@link ConcurrentMap}.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Comparator that treats the sentinel as greater than any other key.
     */
    private static final class NullKeyComparator<T> implements Comparator<Object> {

//         @SuppressWarnings("unchecked")
//         @Override
//         public int compare(Object o1, Object o2) {
//             if ((o1 == NULL_SENTINEL) && (o2 == NULL_SENTINEL))
//                 return 0;
//             // null is last
//             if (o1 == NULL_SENTINEL)
//                 return 1;
//             if (o2 == NULL_SENTINEL)
//                 return -1;
//             // both are non‑null – they must be comparable
//             return ((Comparable<T>) (o1)).compareTo(((T) (o2)));
//         }
    }

    /**
     * Thread‑safe {@link ConcurrentNavigableMap} implementation that tolerates
     * {@code null} keys and values.  Null keys are represented internally by a
     * unique sentinel object that the custom comparator treats as greater than
     * any non‑null key – therefore they appear last in the natural (ascending)
     * ordering.
     *
     * @param <K>
     * 		key type
     * @param <V>
     * 		value type
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Sentinel object used to represent a {@code null} key internally.
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * Comparator that treats the sentinel as greater than any other key.
         */
        private static final class NullKeyComparator<T> implements Comparator<Object> {

            @SuppressWarnings("unchecked")
            @Override
            public int compare(Object o1, Object o2) {
                if ((o1 == NULL_SENTINEL) && (o2 == NULL_SENTINEL))
                    return 0;
                // null is last
                if (o1 == NULL_SENTINEL)
                    return 1;
                if (o2 == NULL_SENTINEL)
                    return -1;
                // both are non‑null – they must be comparable
                return ((Comparable<T>) o1).compareTo((T) o2);
            }
        }

        /**
         * Translate a public key into the internal representation.
         */
        private Object toInternalKey(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        /**
         * Translate an internal key back to the public representation.
         */
        @SuppressWarnings("unchecked")
        private K fromInternalKey(Object internalKey) {
            return internalKey == NULL_SENTINEL ? null : (K) internalKey;
        }

        /* --------------------------------------------------------------------- */
        /* Basic map operations – all delegate to {@code internalMap} after key */
        /* translation. */
        /* --------------------------------------------------------------------- */
        @Override
        public V put(K key, V value) {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            @SuppressWarnings("unchecked")
            V previous = (V) internalMap.put(toInternalKey(key), value);
            return previous;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V get(Object key) {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            return (V) internalMap.get(toInternalKey(key));
        }

        @Override
        public boolean containsKey(Object key) {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            return internalMap.containsKey(toInternalKey(key));
        }

        @Override
        @SuppressWarnings("unchecked")
        public V remove(Object key) {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            return (V) internalMap.remove(toInternalKey(key));
        }

        /* --------------------------------------------------------------------- */
        /* NavigableMap specific operations */
        /* --------------------------------------------------------------------- */
        @Override
        public Map.Entry<K, V> pollLastEntry() {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            if (!(internalMap instanceof ConcurrentSkipListMap))
                throw new ClassCastException("internalMap is not a ConcurrentSkipListMap");
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, Object> skipMap = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Map.Entry<Object, Object> e = skipMap.pollLastEntry();
            if (e == null)
                return null;
            K key = fromInternalKey(e.getKey());
            @SuppressWarnings("unchecked")
            V value = (V) e.getValue();
            return new AbstractMap.SimpleEntry<>(key, value);
        }

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            if (!(internalMap instanceof ConcurrentSkipListMap))
                throw new ClassCastException("internalMap is not a ConcurrentSkipListMap");
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, Object> skipMap = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Map.Entry<Object, Object> e = skipMap.lowerEntry(toInternalKey(key));
            if (e == null)
                return null;
            K k = fromInternalKey(e.getKey());
            @SuppressWarnings("unchecked")
            V v = (V) e.getValue();
            return new AbstractMap.SimpleEntry<>(k, v);
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            if (!(internalMap instanceof ConcurrentSkipListMap))
                throw new ClassCastException("internalMap is not a ConcurrentSkipListMap");
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, Object> skipMap = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Map.Entry<Object, Object> e = skipMap.firstEntry();
            if (e == null)
                return null;
            K k = fromInternalKey(e.getKey());
            @SuppressWarnings("unchecked")
            V v = (V) e.getValue();
            return new AbstractMap.SimpleEntry<>(k, v);
        }

        @Override
        public K firstKey() {
            Map.Entry<K, V> e = firstEntry();
            if (e == null)
                throw new NoSuchElementException();
            return e.getKey();
        }

        /* --------------------------------------------------------------------- */
        /* The remaining methods of the interface are either not needed for the
           current test suite or can be trivially delegated to the underlying
           {@code ConcurrentSkipListMap}. Implementations are provided only to
           satisfy the compiler. */
        /* --------------------------------------------------------------------- */
        @Override
        public Map.Entry<K, V> lastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lastKey() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K ceilingKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K floorKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K higherKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public NavigableSet<K> navigableKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Comparator<? super K> comparator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public Set<K> keySet() {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public V replace(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public Spliterator<Map.Entry<K, V>> spliterator() {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public ConcurrentNavigableMap<K, V> clone() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            throw new UnsupportedOperationException();
        }

        // NOT part of any interface – kept for the test suite but without @Override
        public ConcurrentNavigableMap<K, V> descendingMap(K fromKey, K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }
    }

    /**
     * Comparator that treats the sentinel as greater than any other key.
     */
//     private static final class NullKeyComparator<T> implements Comparator<Object> {

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            if ((o1 == NULL_SENTINEL) && (o2 == NULL_SENTINEL))
                return 0;
            // null is last
            if (o1 == NULL_SENTINEL)
                return 1;
            if (o2 == NULL_SENTINEL)
                return -1;
            // both are non‑null – they must be comparable
            return ((Comparable<T>) o1).compareTo((T) o2);
        }
    }

    /**
     * Comparator that treats the sentinel as greater than any other key.
     */
//     private static final class NullKeyComparator<T> implements Comparator<Object> {

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            if ((o1 == NULL_SENTINEL) && (o2 == NULL_SENTINEL))
                return 0;
            // null is last
            if (o1 == NULL_SENTINEL)
                return 1;
            if (o2 == NULL_SENTINEL)
                return -1;
            // both are non‑null – they must be comparable
            return ((Comparable<T>) o1).compareTo((T) o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state leaks between tests
        map = null;
    }

    /**
     * Returns the number of entries in the map.
     */
    public int size() {
        return internalMap == null ? 0 : internalMap.size();
    }

    /**
     * Returns {@code true} if the map contains no entries.
     */
    public boolean isEmpty() {
        return size() == 0;
    }

    @Test
    void pollLastEntryReturnsHighestKeyWhenNoNullKey() {
        // given
        map.put("a", 1);
        map.put("c", 3);
        // natural ordering: a < b < c
        map.put("b", 2);
        // when
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last, "pollLastEntry should return the last entry");
        assertEquals("c", last.getKey(), "The highest key should be returned");
        assertEquals(3, last.getValue());
        // the entry must have been removed from the map
        assertNull(map.get("c"));
        assertEquals(2, map.size());
    }

    @Test
    void pollLastEntryReturnsNullKeyWhenPresent() {
        // given
        map.put("a", 1);
        // null is considered *last* in the ascending view
        map.put(null, 99);
        map.put("b", 2);
        // when
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last, "pollLastEntry should return an entry");
        assertNull(last.getKey(), "When a null key exists it is the last entry");
        assertEquals(99, last.getValue());
        // null key must be removed
        assertNull(map.get(null));
        // remaining entries are the non‑null ones
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
    }

    @Test
    void pollLastEntryOnEmptyMapReturnsNull() {
        // given an empty map
        // when
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNull(last, "pollLastEntry on an empty map should return null");
    }

    @Test
    void pollLastEntryRemovesOnlyEntry() {
        // given a map with a single entry (non‑null key)
        map.put("only", 42);
        // when
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // then
        assertNotNull(entry);
        assertEquals("only", entry.getKey());
        assertEquals(42, entry.getValue());
        // map must now be empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntryRemovesOnlyNullKeyEntry() {
        // given a map with a single null‑key entry
        map.put(null, 7);
        // when
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // then
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(7, entry.getValue());
        // map must now be empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void pollLastEntryReturnsEntryWithNullValue() {
        // given a map containing a single entry whose value is null
        map.put("x", null);
        // when
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        // then
        assertNotNull(entry, "Entry should not be null");
        assertEquals("x", entry.getKey(), "Key must be preserved");
        assertNull(entry.getValue(), "Value should be null as stored");
        assertTrue(map.isEmpty(), "Map should be empty after polling the only entry");
    }

    @Test
    void pollLastEntryConcurrentModificationSafety() throws Exception {
        // given initial entries a→1, z→99
        map.put("a", 1);
        map.put("z", 99);
        // a separate thread will add m→50 concurrently
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch startLatch = new CountDownLatch(1);
        Future<?> adder = executor.submit(() -> {
            try {
                // wait until poll is about to start
                startLatch.await();
                map.put("m", 50);
            } catch (InterruptedException ignored) {
            }
        });
        // when
        // allow the adder thread to run
        startLatch.countDown();
        Map.Entry<String, Integer> last = map.pollLastEntry();
        // then
        assertNotNull(last);
        assertEquals("z", last.getKey());
        assertEquals(99, last.getValue());
        // z must be gone, but m may be present (added concurrently)
        assertNull(map.get("z"));
        // a and possibly m
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        // m may or may not be present depending on timing, but map must stay consistent
        executor.shutdownNow();
    }

//     @Test
//     void pollLastEntryRespectsCustomReverseComparator() throws Exception {
//         // Build a map with a reverse order comparator via reflection
//         ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>();
//         // replace the protected internalMap with a ConcurrentSkipListMap using reverse order
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         // String implements Comparable, so reverseOrder() works fine
//         ConcurrentSkipListMap<String, Integer> reverseInternal = new ConcurrentSkipListMap<>(Comparator.reverseOrder());
//         internalMapField.set(reverseMap, reverseInternal);
//         // insert entries a→1, b→2, c→3 (natural order)
//         reverseMap.put("a", 1);
//         reverseMap.put("b", 2);
//         reverseMap.put("c", 3);
//         // when
//         Map.Entry<String, Integer> last = reverseMap.pollLastEntry();
//         // then
//         // In reverse order the "last" entry is the smallest key i.e., "a"
//         assertNotNull(last);
//         assertEquals("a", last.getKey());
//         assertEquals(1, last.getValue());
//     }

    @Test
    void pollLastEntryAfterRemovalMapState() {
        // given two entries a→1, b→2
        map.put("a", 1);
        map.put("b", 2);
        // when
        Map.Entry<String, Integer> removed = map.pollLastEntry();
        // then
        assertNotNull(removed);
        assertEquals("b", removed.getKey());
        assertEquals(2, removed.getValue());
        // map state verification
        assertEquals(1, map.size());
        assertEquals("a", map.firstKey(), "After removal the first (and only) key should be 'a'");
        assertTrue(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
    }

    @Test
    void pollLastEntrySequentialConcurrentPolls() throws Exception {
        // given a map with three entries
        map.put("a", 1);
        map.put("m", 50);
        map.put("z", 99);
        // two threads will each call pollLastEntry()
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Map.Entry<String, Integer>>> futures = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            futures.add(executor.submit(() -> {
                startLatch.await();
                return map.pollLastEntry();
            }));
        }
        // trigger both threads
        startLatch.countDown();
        // collect results
        Map.Entry<String, Integer> first = futures.get(0).get();
        Map.Entry<String, Integer> second = futures.get(1).get();
        // both entries must be non‑null and distinct
        assertNotNull(first);
        assertNotNull(second);
        assertNotEquals(first.getKey(), second.getKey(), "Both polls should return different keys");
        // after two polls the map should contain exactly one entry (the remaining one)
        assertEquals(1, map.size());
        // the remaining key must be the smallest of the original three
        assertTrue(map.containsKey("a") || map.containsKey("m"));
        executor.shutdownNow();
    }

    @Test
    void pollLastEntryLargeMapBoundary() {
        // using Integer keys to avoid string parsing
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        // fill 0..1000 inclusive
        for (int i = 0; i <= 1000; i++) {
            intMap.put(i, i);
        }
        // when
        Map.Entry<Integer, Integer> last = intMap.pollLastEntry();
        // then
        assertNotNull(last);
        assertEquals(1000, last.getKey());
        assertEquals(1000, last.getValue());
        assertEquals(1000, intMap.size());
        assertFalse(intMap.containsKey(1000));
    }

//     @Test
//     void pollLastEntryInternalMapIsNullThrowsNPE() throws Exception {
//         // use reflection to set protected internalMap to null
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(map, null);
//         // when / then
//         assertThrows(NullPointerException.class, () -> map.pollLastEntry(), "Calling pollLastEntry when internalMap is null should throw NPE");
//     }

//     @Test
//     void pollLastEntryInternalMapWrongTypeThrowsClassCastException() throws Exception {
//         // replace internalMap with a plain HashMap (not a ConcurrentSkipListMap)
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(map, new HashMap<>());
//         // when / then
//         assertThrows(ClassCastException.class, () -> map.pollLastEntry(), "Calling pollLastEntry when internalMap is not a ConcurrentSkipListMap should throw CCE");
//     }
}