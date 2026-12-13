package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_hashCode_Test {

    /**
     * Cache instance used in each test
     */
    private ThreadedLRUCacheStrategy<Object, Object> cache;

    /**
     * Simple wrapper that returns a fixed hash code (can be negative or extreme).
     */
    private static final class FixedHash {

        private final int fixedHash;

        FixedHash(int fixedHash) {
            this.fixedHash = fixedHash;
        }

        @Override
        public int hashCode() {
            return fixedHash;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // capacity = 10, cleanup delay = 100 ms (values are arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(10, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that background purge tasks do not retain state
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Creates a {@link ThreadedLRUCacheStrategy.Node} instance via reflection.
     * The Node class is package‑private, so we use reflection to instantiate it.
     */
//     private static ThreadedLRUCacheStrategy.Node<Object, Object> createNode(Object key, Object value) throws Exception {
//         // The inner class name is Outer$Node
//         Class<?> nodeClass = Class.forName(ThreadedLRUCacheStrategy.class.getName() + "$Node");
//         java.lang.reflect.Constructor<?> ctor = nodeClass.getDeclaredConstructor(Object.class, Object.class);
//         ctor.setAccessible(true);
//         return ctor.newInstance(key, value);
//     }

    @Test
    void hashCode_ofEmptyCache_isOne() {
        int actual = cache.hashCode();
        assertEquals(1, actual, "Empty cache should have hashCode 1");
    }

    @Test
    void hashCode_withSingleEntry_matchesManualComputation() {
        Object key = "key1";
        Object value = "value1";
        cache.put(key, value);
        int actual = cache.hashCode();
        int expected = 1;
        for (Map.Entry<Object, Object> e : cache.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            expected = 31 * expected + (k == null ? 0 : k.hashCode());
            expected = 31 * expected + (v == null ? 0 : v.hashCode());
        }
        assertEquals(expected, actual, "hashCode should match manual computation for a single entry");
    }

    @Test
    void hashCode_withMultipleEntries_matchesManualComputation() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        cache.put("c", 3);
        int actual = cache.hashCode();
        int expected = 1;
        for (Map.Entry<Object, Object> e : cache.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            expected = 31 * expected + (k == null ? 0 : k.hashCode());
            expected = 31 * expected + (v == null ? 0 : v.hashCode());
        }
        assertEquals(expected, actual, "hashCode should match manual computation for multiple entries");
    }

    @Test
    void hashCode_changesWhenCacheIsModified() {
        int hashEmpty = cache.hashCode();
        cache.put("x", "y");
        int hashAfterAdd = cache.hashCode();
        assertNotEquals(hashEmpty, hashAfterAdd, "hashCode should change after adding an entry");
        cache.remove("x");
        int hashAfterRemove = cache.hashCode();
        assertEquals(hashEmpty, hashAfterRemove, "hashCode should revert to empty value after removal");
    }

    @Test
    void hashCode_singleEntry_nonNullKeyAndValue_expectedValue() {
        cache.put("a", "b");
        int actual = cache.hashCode();
        assertEquals(4066, actual, "Expected hashCode 4066 for single entry (\"a\",\"b\")");
    }

    @Test
    void hashCode_singleEntry_nullKey_expectedValue() {
        cache.put(null, "b");
        int actual = cache.hashCode();
        assertEquals(1059, actual, "Expected hashCode 1059 for entry (null,\"b\")");
    }

    @Test
    void hashCode_singleEntry_nullValue_expectedValue() {
        cache.put("a", null);
        int actual = cache.hashCode();
        assertEquals(3968, actual, "Expected hashCode 3968 for entry (\"a\",null)");
    }

    @Test
    void hashCode_multipleEntries_deterministicOrder_expectedValue() throws Exception {
        // Create node objects via reflection
        Object node1 = createNode("a", "b");
        Object node2 = createNode("c", null);
        // Mock a ConcurrentMap whose values() collection preserves insertion order
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        Collection<Object> ordered = new LinkedHashSet<>();
        ordered.add(node1);
        ordered.add(node2);
        when(mockMap.values()).thenReturn(ordered);
        // Replace the private final field 'cache' via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, mockMap);
        int actual = cache.hashCode();
        assertEquals(3910495, actual, "Expected deterministic hashCode 3910495 for ordered entries (\"a\",\"b\"), (\"c\",null)");
    }

    @Test
    void hashCode_multipleEntries_allNonNull_expectedValue() {
        cache.put("a", "b");
        cache.put("c", "d");
        cache.put("e", "f");
        int actual = cache.hashCode();
        assertEquals(-536882268, actual, "Expected hashCode -536882268 for three non‑null entries");
    }

    @Test
    void hashCode_multipleEntries_nullKeyAndValueCombinations_expectedValue() {
        cache.put(null, "x");
        cache.put("y", null);
        cache.put(null, null);
        int actual = cache.hashCode();
        assertEquals(1001930912, actual, "Expected hashCode 1,001,930,912 for mixed null entries");
    }

    @Test
    void hashCode_customObjectsSpecificHashCodes_expectedValue() {
        FixedHash key1 = new FixedHash(0);
        FixedHash value1 = new FixedHash(-1);
        FixedHash key2 = new FixedHash(Integer.MAX_VALUE);
        FixedHash value2 = new FixedHash(Integer.MIN_VALUE);
        cache.put(key1, value1);
        cache.put(key2, value2);
        int actual = cache.hashCode();
        assertEquals(922529, actual, "Expected hashCode 922,529 for custom objects with fixed hash codes");
    }

    @Test
    void hashCode_afterRemovalOfEntry_expectedValue() {
        cache.put("a", "b");
        cache.put("c", null);
        cache.remove("c");
        int actual = cache.hashCode();
        assertEquals(4066, actual, "Expected hashCode 4066 after removing entry (\"c\",null)");
    }

    @Test
    void hashCode_afterPutAllWithMixedNulls_expectedValue() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("g", "h");
        source.put("i", null);
        cache.putAll(source);
        int actual = cache.hashCode();
        assertEquals(4095193, actual, "Expected hashCode 4,095,193 after putAll with mixed nulls");
    }

    @Test
    void hashCode_cacheFieldIsNull_throwsNPE() throws Exception {
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.hashCode(), "Expected NullPointerException when internal cache field is null");
    }

    @Test
    void hashCode_nodeEntryIsNull_throwsNPE() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        Collection<Object> collection = new ArrayList<>();
        // a null node
        collection.add(null);
        when(mockMap.values()).thenReturn(collection);
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, mockMap);
        assertThrows(NullPointerException.class, () -> cache.hashCode(), "Expected NullPointerException when a node in cache.values() is null");
    }

    @Test
    void hashCode_keyHashCodeThrowsRuntimeException_propagates() {
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("key fail");
            }
        };
        cache.put(badKey, "value");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.hashCode(), "Expected RuntimeException to propagate from key.hashCode()");
        assertEquals("key fail", ex.getMessage());
    }

    @Test
    void hashCode_valueHashCodeThrowsRuntimeException_propagates() {
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("value fail");
            }
        };
        cache.put("key", badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.hashCode(), "Expected RuntimeException to propagate from value.hashCode()");
        assertEquals("value fail", ex.getMessage());
    }
}