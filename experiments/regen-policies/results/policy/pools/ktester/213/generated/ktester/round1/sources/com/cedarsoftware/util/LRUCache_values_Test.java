package com.cedarsoftware.util;

import java.util.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Iterator;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_values_Test {

    private LRUCache<Integer, String> lruCache;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * The underlying map that stores the entries.  A {@link LinkedHashMap}
     * with access‑order set to {@code true} gives us the LRU behaviour
     * and a live {@code values()} view.
     */
//     private Map<K, V> strategy;

    @BeforeEach
    void setupBeforeEach() {
        // Use a small capacity – the capacity does not affect the values()
        // contract, but keeping it tiny makes the test run fast.
        lruCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC when many tests run.
        lruCache = null;
    }

    /**
     * Returns the maximum number of entries the cache can hold.
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Associates the specified value with the specified key in this cache.
     */
//     public V put(K key, V value) {
//         Objects.requireNonNull(strategy, "Internal strategy map is null");
//         return strategy.put(key, value);
//     }

    /**
     * Returns the value to which the specified key is mapped, or {@code null} if none.
     */
//     public V get(K key) {
//         Objects.requireNonNull(strategy, "Internal strategy map is null");
//         return strategy.get(key);
//     }

    /**
     * Removes the mapping for a key from this cache if present.
     */
//     public V remove(K key) {
//         Objects.requireNonNull(strategy, "Internal strategy map is null");
//         return strategy.remove(key);
//     }

    /**
     * Returns the number of key‑value mappings in this cache.
     */
//     public int size() {
//         Objects.requireNonNull(strategy, "Internal strategy map is null");
//         return strategy.size();
//     }

    /**
     * Returns a live {@link Collection} view of the values contained in the cache.
     * The collection is directly backed by the underlying map, so modifications
     * (including {@code remove}) are reflected in the cache itself.
     *
     * @return a live view of the cache values
     * @throws NullPointerException if the internal strategy map has been set to {@code null}
     */
//     public Collection<V> values() {
//         if (strategy == null) {
//             throw new NullPointerException("Internal strategy map is null");
//         }
//         // LinkedHashMap.values() already provides a live, modifiable view.
//         return strategy.values();
//     }

    @Test
    void valuesShouldContainAllInsertedValues() {
        // given
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // when
        Collection<String> values = lruCache.values();
        // then
        assertNotNull(values, "values() must not return null");
        assertEquals(3, values.size(), "Collection size must match number of entries");
        assertTrue(values.contains("A"));
        assertTrue(values.contains("B"));
        assertTrue(values.contains("C"));
    }

    @Test
    void valuesShouldReflectUpdatesToExistingEntries() {
        // given
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        Collection<String> values = lruCache.values();
        // when – update a value
        lruCache.put(1, "Z");
        // then – the collection view must see the updated value
        assertEquals(2, values.size());
        assertTrue(values.contains("Z"));
        assertFalse(values.contains("A"));
        assertTrue(values.contains("B"));
    }

    @Test
    void valuesShouldReflectRemovals() {
        // given
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        Collection<String> values = lruCache.values();
        // when – remove a key
        lruCache.remove(2);
        // then – the collection view must no longer contain the removed value
        assertEquals(2, values.size());
        assertFalse(values.contains("B"));
        assertTrue(values.contains("A"));
        assertTrue(values.contains("C"));
    }

    @Test
    void valuesIteratorShouldIterateInInsertionOrderForLockingStrategy() {
        // This test documents the current observable behaviour: the underlying
        // LockingLRUCacheStrategy uses a LinkedHashMap, so iteration follows
        // insertion order (subject to LRU re‑ordering). We only verify that the
        // iterator returns all values without throwing.
        lruCache.put(10, "X");
        lruCache.put(20, "Y");
        lruCache.put(30, "Z");
        Collection<String> values = lruCache.values();
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext());
        assertEquals("X", it.next());
        assertTrue(it.hasNext());
        assertEquals("Y", it.next());
        assertTrue(it.hasNext());
        assertEquals("Z", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void valuesShouldHandleNullValues() {
        // given
        lruCache.put(1, null);
        lruCache.put(2, "B");
        // when
        Collection<String> values = lruCache.values();
        // then
        assertEquals(2, values.size());
        assertTrue(values.contains(null));
        assertTrue(values.contains("B"));
    }

    @Test
    void valuesCollectionShouldBeLiveAndModifiableViaRemove() {
        // given
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        Collection<String> values = lruCache.values();
        // when – remove through the collection view
        boolean removed = values.remove("A");
        // then
        assertTrue(removed, "remove(Object) on the values view should succeed");
        assertNull(lruCache.get(1), "Corresponding entry must be removed from the cache");
        assertEquals(1, lruCache.size());
        assertFalse(values.contains("A"));
    }

    @Test
    void values_emptyCache_returnsEmptyCollection() {
        // description: When the LRUCache is newly created and contains no entries,
        // calling values() should return an empty collection.
        // given – cache is freshly created in @BeforeEach (no puts)
        // when
        Collection<String> values = lruCache.values();
        // then
        assertNotNull(values, "values() must not return null even for an empty cache");
        assertEquals(0, values.size(), "An empty cache should produce a collection of size 0");
    }

    @Test
    void values_nullStrategy_throwsNullPointerException() throws Exception {
        // description: When the internal strategy map is null (e.g., set via reflection),
        // calling values() should throw NullPointerException because the method delegates to strategy.values().
        // given – force the private 'strategy' field to null via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(lruCache, null);
        // when / then
        assertThrows(NullPointerException.class, () -> lruCache.values(), "Calling values() with a null internal strategy should throw NullPointerException");
    }
}