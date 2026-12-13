package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_keySet_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Common capacity and cleanup delay for the cache under test.
     */
    private static final int CAPACITY = 10;

    private static final int CLEANUP_DELAY_MILLIS = 100;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for every test case.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that subsequent tests start clean.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    @Test
    void keySet_returnsAllInsertedKeys() {
        // given
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // when
        Set<String> keys = cache.keySet();
        // then
        assertEquals(3, keys.size(), "keySet should contain exactly three keys");
        assertTrue(keys.containsAll(Set.of("one", "two", "three")), "keySet should contain the keys that were put into the cache");
        // The returned set must be unmodifiable – verify that attempts to modify it fail.
        assertThrows(UnsupportedOperationException.class, () -> keys.add("four"));
    }

    @Test
    void keySet_isUnmodifiableView() {
        // given
        cache.put("alpha", 100);
        Set<String> keys = cache.keySet();
        // when / then
        assertTrue(keys.contains("alpha"));
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("alpha"));
        assertThrows(UnsupportedOperationException.class, () -> keys.clear());
        // Ensure that the underlying cache is still intact after the failed modification attempts.
        assertEquals(1, cache.size(), "Cache size should remain unchanged after attempts to modify the keySet view");
        assertEquals(100, cache.get("alpha"));
    }

    @Test
    void keySet_returnsEmptySetForEmptyCache() {
        // When the cache is empty, keySet should be empty and unmodifiable.
        Set<String> keys = cache.keySet();
        assertTrue(keys.isEmpty(), "keySet of an empty cache must be empty");
        assertThrows(UnsupportedOperationException.class, () -> keys.add("any"));
        assertThrows(UnsupportedOperationException.class, () -> keys.remove("any"));
    }

    @Test
    void keySet_isSnapshotIndependentFromSubsequentCacheChanges() {
        // Populate cache with two keys.
        cache.put("one", 1);
        cache.put("two", 2);
        // Obtain a snapshot.
        Set<String> snapshot = cache.keySet();
        // Modify the underlying cache.
        cache.remove("two");
        // Snapshot must remain unchanged.
        assertEquals(Set.of("one", "two"), snapshot, "Snapshot must retain keys that existed at the time of keySet() call");
        // Underlying cache reflects the removal.
        assertFalse(cache.keySet().contains("two"));
    }

    @Test
    void keySet_snapshotRemainsAfterClear() {
        // Populate cache.
        cache.put("x", 10);
        cache.put("y", 20);
        Set<String> snapshot = cache.keySet();
        // Clear the cache.
        cache.clear();
        // Snapshot must stay the same.
        assertEquals(Set.of("x", "y"), snapshot, "Snapshot taken before clear() must not be affected by the clear operation");
        // A fresh call after clear must be empty.
        assertTrue(cache.keySet().isEmpty(), "keySet after clear() should be empty");
    }

    @Test
    void keySet_includesKeysWhenValuesAreNull() {
        // Insert entries with null values.
        cache.put("k1", null);
        cache.put("k2", null);
        Set<String> keys = cache.keySet();
        assertEquals(Set.of("k1", "k2"), keys, "Keys should be present even when their associated values are null");
    }

    @Test
    void keySet_throwsNPEWhenNullNodeInCache() throws Exception {
        // Inject a null Node into the internal map via reflection.
        ConcurrentMap<String, Object> internalMap = getInternalCacheMap();
        internalMap.put("dummy", null);
        // Expect NPE when iterating over cache.values().
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet() should throw NPE when a null node is present in the internal map");
    }

    @Test
    void keySet_throwsNPEWhenNodeHasNullKey() throws Exception {
        // Create a Node instance whose key field is null.
        Object nullKeyNode = createNode(null, 42);
        // Insert the malformed node directly into the internal map.
        ConcurrentMap<String, Object> internalMap = getInternalCacheMap();
        internalMap.put("any", nullKeyNode);
        // The ConcurrentSet used by keySet does not allow null elements, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet() should throw NPE when a node with a null key is stored");
    }

    @Test
    void keySet_throwsNPEWhenInternalCacheReferenceIsNull() throws Exception {
        // Set the private final field `cache` to null via reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // Any call to keySet should now throw NPE.
        assertThrows(NullPointerException.class, () -> cache.keySet(), "keySet() should throw NPE when the internal cache reference is null");
    }

    /**
     * Retrieves the private {@code cache} field from the {@link ThreadedLRUCacheStrategy}
     * instance using reflection.
     *
     * @return the internal {@code ConcurrentMap} used by the cache.
     * @throws Exception if reflection fails.
     */
//     @SuppressWarnings("unchecked")
//     private ConcurrentMap<String, ThreadedLRUCacheStrategy.Node<String, Integer>> getInternalCacheMap() throws Exception {
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         return (ConcurrentMap<String, Object>) cacheField.get(cache);
//     }

    /**
     * Creates an instance of the private static inner class {@code Node}.
     *
     * @param key   the key to set (may be {@code null} for negative tests)
     * @param value the value to set (may be {@code null})
     * @return a new {@code Node} instance with the supplied fields.
     * @throws Exception if reflection fails.
     */
//     @SuppressWarnings("unchecked")
//     private ThreadedLRUCacheStrategy.Node<String, Integer> createNode(String key, Integer value) throws Exception {
//         // Obtain the inner class.
//         Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy$Node");
//         // Find a constructor that matches (Object key, Object value) or a no‑arg constructor.
//         for (var ctor : nodeClass.getDeclaredConstructors()) {
//             if (ctor.getParameterCount() == 2) {
//                 ctor.setAccessible(true);
//                 return ctor.newInstance(key, value);
//             }
//         }
//         // Fallback: use no‑arg constructor and set fields manually.
//         var noArgCtor = nodeClass.getDeclaredConstructor();
//         noArgCtor.setAccessible(true);
//         Object node = noArgCtor.newInstance();
//         // Set the 'key' field.
//         Field keyField = nodeClass.getDeclaredField("key");
//         keyField.setAccessible(true);
//         keyField.set(node, key);
//         // Set the 'value' field if it exists.
//         try {
//             Field valueField = nodeClass.getDeclaredField("value");
//             valueField.setAccessible(true);
//             valueField.set(node, value);
//         } catch (NoSuchFieldException ignored) {
//             // If the implementation does not expose a value field, we ignore it – the test only cares about the key.
//         }
//         return node;
//     }
}