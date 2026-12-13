package com.cedarsoftware.util;

import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.Comparator;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollFirstEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Unique sentinel used to represent a {@code null} key inside the delegate map.
     */
    private static final Object NULL_KEY = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC in large test suites
        map = null;
        map = null;
    }

    private Object maskNull(Object key) {
        return key == null ? NULL_KEY : key;
    }

    /**
     * Verify that {@code pollFirstEntry()} returns the lowest (first) entry,
     * removes it from the map and returns a proper {@link Entry} wrapper.
     */
    @Test
    void testPollFirstEntryNormal() {
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "pollFirstEntry should return a non‑null entry when map is non‑empty");
        assertEquals("a", entry.getKey(), "Returned entry should have the smallest key");
        assertEquals(1, entry.getValue(), "Returned entry should have the correct value");
        assertNull(map.get("a"), "The polled entry should no longer be present in the map");
        assertEquals(2, map.size(), "Map size should decrease by one after polling");
    }

    /**
     * Verify that a map containing a {@code null} key (which is treated as the
     * *last* key) does not return the null key when {@code pollFirstEntry()}
     * is invoked. The method should return the first non‑null key entry, or
     * {@code null} if only a null key is present.
     */
    @Test
    void testPollFirstEntryWithNullKey() {
        // null key is treated as the *last* key
        map.put(null, 100);
        map.put("x", 10);
        map.put("y", 20);
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "pollFirstEntry should return the first non‑null entry");
        assertEquals("x", entry.getKey(), "Null key is considered last, so it must not be returned");
        assertEquals(10, entry.getValue());
        // null key must still be present
        assertEquals(100, map.get(null), "Null key entry should remain after polling first non‑null entry");
        assertEquals(2, map.size(), "Map size should reflect removal of only the polled entry");
    }

    /**
     * When the map contains only a {@code null} key, {@code pollFirstEntry()}
     * should return {@code null} because null keys are ordered last.
     */
    @Test
    void testPollFirstEntryOnlyNullKey() {
        map.put(null, 999);
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNull(entry, "pollFirstEntry should return null when only a null key (last) is present");
        assertEquals(1, map.size(), "Map should remain unchanged because nothing was polled");
        assertEquals(999, map.get(null), "Null key entry must still be present");
    }

    /**
     * Polling an empty map must return {@code null}.
     */
    @Test
    void testPollFirstEntryEmptyMap() {
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNull(entry, "pollFirstEntry on an empty map should return null");
        assertEquals(0, map.size(), "Map size must stay at zero");
    }

    @Test
    void testPollFirstEntrySingleEntry() {
        map.put("apple", 1);
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "Expected a non‑null entry for a map with a single element");
        assertEquals("apple", entry.getKey());
        assertEquals(1, entry.getValue());
        // Verify removal
        assertNull(map.get("apple"));
        assertEquals(0, map.size());
    }

    @Test
    void testPollFirstEntryMultipleEntriesOrdering() {
        // natural ordering: "banana" < "cherry" < "date"
        map.put("cherry", 3);
        map.put("date", 4);
        map.put("banana", 2);
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry);
        assertEquals("banana", entry.getKey(), "Should return the lowest key according to natural order");
        assertEquals(2, entry.getValue());
        // Verify that the map now contains the remaining entries
        assertNull(map.get("banana"));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("cherry"));
        assertTrue(map.containsKey("date"));
    }

    @Test
    void testPollFirstEntryNullValue() {
        map.put("eggplant", null);
        Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry);
        assertEquals("eggplant", entry.getKey());
        assertNull(entry.getValue(), "Value should be null as stored");
        // Ensure removal
        assertNull(map.get("eggplant"));
        assertEquals(0, map.size());
    }

    @Test
    void testPollFirstEntryNullKeyAndNullValue() {
        map.put(null, null);
        Entry<String, Integer> entry = map.pollFirstEntry();
        // Null key is ordered last; therefore pollFirstEntry should return null
        assertNull(entry, "Null key is ordered last; pollFirstEntry should return null when only a null key exists");
        assertEquals(1, map.size(), "Map must remain unchanged");
        assertNull(map.get(null));
    }

//     @Test
//     void testPollFirstEntryCustomComparator() throws Exception {
//         // Replace the internal map with one that uses a reverse‑order comparator
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         ConcurrentSkipListMap<Object, Object> reverseMap = new ConcurrentSkipListMap<>(Comparator.reverseOrder());
//         internalMapField.set(map, reverseMap);
//         // Populate entries – natural order would be a<b<c, but reverse order makes c the "lowest"
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put("c", 3);
//         Entry<String, Integer> entry = map.pollFirstEntry();
//         assertNotNull(entry);
//         assertEquals("c", entry.getKey(), "With reverse comparator, 'c' is the lowest key");
//         assertEquals(3, entry.getValue());
//         // Verify removal of the polled entry
//         assertNull(map.get("c"));
//         assertEquals(2, map.size());
//     }

    @Test
    void testPollFirstEntryMultipleCalls() {
        map.put("alpha", 1);
        map.put("beta", 2);
        // First poll – should return "alpha"
        Entry<String, Integer> first = map.pollFirstEntry();
        assertNotNull(first);
        assertEquals("alpha", first.getKey());
        assertEquals(1, first.getValue());
        // Second poll – should return "beta"
        Entry<String, Integer> second = map.pollFirstEntry();
        assertNotNull(second);
        assertEquals("beta", second.getKey());
        assertEquals(2, second.getValue());
        // Map must now be empty
        assertEquals(0, map.size());
        assertNull(map.pollFirstEntry(), "Further polling an empty map should return null");
    }

    @Test
    void testPollFirstEntryNullInternalMapThrowsNPE() throws Exception {
        // Use reflection to set the internal map reference to null
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // The method should throw NPE because it attempts to operate on a null reference
        assertThrows(NullPointerException.class, () -> map.pollFirstEntry(), "When internalMap is null, pollFirstEntry should throw NullPointerException");
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskNull(Object key) {
//         return key == NULL_KEY ? null : (K) key;
//     }

//     @Override
//     public V put(K key, V value) {
//         @SuppressWarnings("unchecked")
//         V previous = (V) ((ConcurrentMap<Object, Object>) internalMap).put(maskNull(key), value);
//         return previous;
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         V v = (V) ((ConcurrentMap<Object, Object>) internalMap).get(maskNull(key));
//         return v;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return ((ConcurrentMap<Object, Object>) internalMap).containsKey(maskNull(key));
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         V v = (V) ((ConcurrentMap<Object, Object>) internalMap).remove(maskNull(key));
//         return v;
//     }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         @SuppressWarnings("unchecked")
//         Map.Entry<Object, V> e = ((ConcurrentSkipListMap<Object, V>) internalMap).firstEntry();
//         if (e == null)
//             return null;
//         K k = unmaskNull(e.getKey());
//         return new SimpleEntry<>(k, e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         // Obtain the first entry from the underlying skip‑list map.
//         @SuppressWarnings("unchecked")
//         Map.Entry<Object, V> e = ((ConcurrentSkipListMap<Object, V>) internalMap).firstEntry();
//         // No entries at all → return null.
//         if (e == null)
//             return null;
//         // If the key is the sentinel representing a null key, the contract
//         // states that null keys are *last*.  Therefore pollFirstEntry must
//         // behave as if the map were empty and return null, leaving the entry
//         // untouched.
//         if (e.getKey() == NULL_KEY)
//             return null;
//         // Remove the entry from the internal map and return a wrapper that
//         // presents the external (unmasked) key.
//         ((ConcurrentSkipListMap<Object, V>) internalMap).remove(e.getKey());
//         K k = unmaskNull(e.getKey());
//         return new SimpleEntry<>(k, e.getValue());
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K lowerKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K floorKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K ceilingKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K higherKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K firstKey() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K lastKey() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public java.util.NavigableSet<K> navigableKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public java.util.NavigableSet<K> descendingKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public java.util.NavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public java.util.SortedMap<K, V> subMap(K fromKey, K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public java.util.SortedMap<K, V> headMap(K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public java.util.SortedMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException();
//     }
}