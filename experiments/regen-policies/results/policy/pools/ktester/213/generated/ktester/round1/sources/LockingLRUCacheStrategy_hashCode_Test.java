package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_hashCode_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache to aid GC (not strictly required)
        cache.clear();
    }

    /**
     * Computes the expected hash code using the same algorithm as the class under test.
     */
    private static int computeExpectedHash(Map<?, ?> map) {
        int hash = 1;
        for (Map.Entry<?, ?> e : map.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            hash = 31 * hash + (k == null ? 0 : k.hashCode());
            hash = 31 * hash + (v == null ? 0 : v.hashCode());
        }
        return hash;
    }

    /**
     * Inserts an entry directly into the cache's internal linked list via reflection.
     * This is used for tests where we need an entry whose key or value throws on hashCode().
     */
    private static void insertEntryViaReflection(LockingLRUCacheStrategy<?, ?> cache, Object key, Object value) {
        try {
            // Access the private Node class
            Class<?> nodeClass = Class.forName("com.cedarsoftware.util.cache.LockingLRUCacheStrategy$Node");
            // Create a new node instance
            Object node = java.lang.reflect.Proxy.newProxyInstance(nodeClass.getClassLoader(), new Class[] { nodeClass }, (proxy, method, args) -> {
                if ("key".equals(method.getName()))
                    return key;
                if ("value".equals(method.getName()))
                    return value;
                if ("next".equals(method.getName()))
                    return null;
                return null;
            });
            // Locate the tail node to insert before it
            Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
            tailField.setAccessible(true);
            Object tailNode = tailField.get(cache);
            // Insert the new node just before tail
            Field prevField = nodeClass.getDeclaredField("prev");
            prevField.setAccessible(true);
            Field nextField = nodeClass.getDeclaredField("next");
            nextField.setAccessible(true);
            // Find the node that is currently before tail
            Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
            headField.setAccessible(true);
            Object headNode = headField.get(cache);
            Object current = headNode;
            while (true) {
                Object nxt = nextField.get(current);
                if (nxt == tailNode)
                    break;
                current = nxt;
            }
            // Wire the new node into the list
            nextField.set(node, tailNode);
            prevField.set(node, current);
            nextField.set(current, node);
            prevField.set(tailNode, node);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void hashCode_ofEmptyCache_isOne() {
        // An empty cache never enters the loop, so the result should be the initial value 1
        assertEquals(1, cache.hashCode(), "hashCode of an empty cache should be 1");
    }

    @Test
    void hashCode_matchesManualComputation() {
        // Populate the cache with a mixture of normal, null key and null value entries
        cache.put("one", 1);
        // null key
        cache.put(null, 2);
        // null value
        cache.put("three", null);
        cache.put("four", 4);
        // Manual computation that mirrors the algorithm inside LockingLRUCacheStrategy.hashCode()
        int expected = 1;
        for (var entry : cache.entrySet()) {
            Object key = entry.getKey();
            Object value = entry.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, cache.hashCode(), "hashCode should be equal to the manual computation based on the map entries");
    }

    @Test
    void hashCode_isConsistentAcrossCalls() {
        cache.put("a", 10);
        cache.put("b", 20);
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode should be consistent when the cache is not modified");
    }

    @Test
    void hashCode_changesWhenCacheIsModified() {
        cache.put("x", 100);
        int hashBefore = cache.hashCode();
        // modify cache
        cache.put("y", 200);
        int hashAfter = cache.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after the cache content is modified");
    }

    // ---------- basic scenarios with deterministic expected values ----------
    @Test
    void hashCode_singleNonNullEntry() {
        cache.put("A", 10);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Single entry hashCode should match manual computation");
    }

    @Test
    void hashCode_multipleDistinctEntries() {
        cache.put("A", 1);
        cache.put("B", 2);
        cache.put("C", 3);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Multiple entries hashCode should follow insertion order");
    }

    @Test
    void hashCode_nullKeyNonNullValue() {
        cache.put(null, 42);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Entry with null key should treat key hash as 0");
    }

    @Test
    void hashCode_nonNullKeyNullValue() {
        cache.put("key", null);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Entry with null value should treat value hash as 0");
    }

    @Test
    void hashCode_mixedNulls() {
        cache.put(null, null);
        cache.put("X", null);
        cache.put(null, 5);
        cache.put("Y", 6);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Mixed null key/value entries should be handled correctly");
    }

    // ---------- key update ----------
    @Test
    void hashCode_keyUpdateProducesUpdatedHash() {
        cache.put("A", 1);
        // update same key
        cache.put("A", 2);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Updating an existing key should replace the old value in the hash calculation");
    }

    // ---------- removal ----------
    @Test
    void hashCode_afterRemoval() {
        cache.put("A", 1);
        cache.put("B", 2);
        cache.remove("A");
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "Hash after removal should reflect remaining entries only");
    }

    // ---------- clear after entries ----------
    @Test
    void hashCode_afterClearReturnsOne() {
        cache.put("X", 10);
        cache.put("Y", 20);
        cache.clear();
        assertEquals(1, cache.hashCode(), "Clearing the cache should reset hashCode to the initial value 1");
    }

    // ---------- putAll integration ----------
    @Test
    void hashCode_putAllMatchesSequentialPuts() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("A", 1);
        map.put("B", 2);
        cache.putAll(map);
        int expected = computeExpectedHash(cache);
        assertEquals(expected, cache.hashCode(), "hashCode after putAll must equal manual computation based on map entries");
    }

    // ---------- order sensitivity ----------
    @Test
    void hashCode_orderSensitivity_forward() {
        cache.put("A", 1);
        cache.put("B", 2);
        int forward = cache.hashCode();
        cache.clear();
        cache.put("B", 2);
        cache.put("A", 1);
        int reverse = cache.hashCode();
        assertNotEquals(forward, reverse, "Different insertion orders must produce different hash codes");
    }

    // ---------- extreme hash codes ----------
    @Test
    void hashCode_extremeHashValues() {
        // Custom key/value whose hashCode returns extreme values
        Object maxKey = new Object() {

            @Override
            public int hashCode() {
                return Integer.MAX_VALUE;
            }
        };
        Object minusOneValue = new Object() {

            @Override
            public int hashCode() {
                return -1;
            }
        };
        // Use raw types to allow insertion of these objects
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Object, Object> rawCache = new LockingLRUCacheStrategy<>(CAPACITY);
        rawCache.put(maxKey, minusOneValue);
        int expected = computeExpectedHash(rawCache);
        assertEquals(expected, rawCache.hashCode(), "Hash calculation must correctly handle overflow and extreme hash codes");
    }

    // ---------- key hashCode throws ----------
    @Test
    void hashCode_keyHashCodeExceptionPropagates() {
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("key failure");
            }
        };
        cache.put("good", 1);
        // The cache accepts the bad key (null allowed) – we insert it via reflection to avoid early hash usage
        insertEntryViaReflection(cache, badKey, 2);
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from key.hashCode() must propagate unchanged");
        assertEquals("key failure", ex.getMessage());
    }

    // ---------- value hashCode throws ----------
    @Test
    void hashCode_valueHashCodeExceptionPropagates() {
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("value failure");
            }
        };
        cache.put("good", 1);
        // Insert entry with bad value via reflection
        insertEntryViaReflection(cache, "badKey", badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from value.hashCode() must propagate unchanged");
        assertEquals("value failure", ex.getMessage());
    }

    // ---------- internal linked‑list corruption (NullPointerException) ----------
    @Test
    void hashCode_internalListCorruptionThrowsNPE() throws Exception {
        cache.put("a", 1);
        cache.put("b", 2);
        // Corrupt the internal linked list: set head.next = null
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object headNode = headField.get(cache);
        Field nextField = headNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        // break the chain
        nextField.set(headNode, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Corrupted linked list should cause NullPointerException during hashCode traversal");
    }

    // ---------- lock unlock illegal state ----------
    @Test
    void hashCode_unlockThrowsIllegalMonitorStateException() throws Exception {
        // Replace the internal lock with a custom implementation whose unlock() throws
        Lock badLock = new Lock() {

            @Override
            public void lock() {
            }

            @Override
            public void lockInterruptibly() throws InterruptedException {
            }

            @Override
            public boolean tryLock() {
                return true;
            }

            @Override
            public boolean tryLock(long time, java.util.concurrent.TimeUnit unit) throws InterruptedException {
                return true;
            }

            @Override
            public void unlock() {
                throw new IllegalMonitorStateException("unlock failure");
            }

            @Override
            public java.util.concurrent.locks.Condition newCondition() {
                throw new UnsupportedOperationException();
            }
        };
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(cache, badLock);
        // ensure there is something to hash
        cache.put("x", 1);
        IllegalMonitorStateException ex = assertThrows(IllegalMonitorStateException.class, cache::hashCode, "Exception from unlock() should propagate");
        assertEquals("unlock failure", ex.getMessage());
    }
}
