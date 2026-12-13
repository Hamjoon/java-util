package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_containsKey_Test {

    /**
     * Cache instance used by each test
     */
    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Individual tests will call setUp(strategy) themselves.
        cache = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean slate.
        if (cache != null) {
            cache.clear();
            cache.shutdown();
        }
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the thread‑pool used by the threaded strategy.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * All supported strategy types for the LRUCache
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper that creates a cache with a small capacity (3) for the given strategy.
     */
    private void setUp(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Helper that injects a mock {@code Map} into the private {@code strategy} field.
     */
    private void injectMockStrategy(Map<Integer, String> mockStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockStrategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void containsKey_returnsTrueForExistingKey(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        assertTrue(cache.containsKey(1), "Key 1 should be present");
        assertTrue(cache.containsKey(2), "Key 2 should be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void containsKey_returnsFalseForMissingKey(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        assertFalse(cache.containsKey(99), "Key 99 has never been added");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void containsKey_handlesNullKey(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(null, "nullValue");
        assertTrue(cache.containsKey(null), "Cache must recognise a null key");
        assertFalse(cache.containsKey(123), "Non‑existent non‑null key should be false");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void containsKey_reflectsEvictionPolicy(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // Fill cache to capacity
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it most‑recently used
        assertEquals("A", cache.get(1));
        // Adding a fourth entry forces eviction of the least‑recently used (key 2)
        cache.put(4, "D");
        // Because the threaded strategy evicts asynchronously, wait briefly.
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            if (!cache.containsKey(2) && cache.containsKey(1) && cache.containsKey(4)) {
                break;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
        assertTrue(cache.containsKey(1), "Key 1 should still be present");
        assertTrue(cache.containsKey(4), "Key 4 should be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void containsKey_returnsFalseAfterClear(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        assertTrue(cache.containsKey(10));
        assertTrue(cache.containsKey(20));
        cache.clear();
        assertFalse(cache.containsKey(10), "Cache was cleared, key 10 must be absent");
        assertFalse(cache.containsKey(20), "Cache was cleared, key 20 must be absent");
    }

//     @Test
//     void containsKey_keyPresent_usingMockStrategy() throws Exception {
//         setUp(LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.containsKey(42)).thenReturn(true);
//         injectMockStrategy(mockStrategy);
//         assertTrue(cache.containsKey(42), "Mocked strategy reports key present");
//         verify(mockStrategy, times(1)).containsKey(42);
//     }

//     @Test
//     void containsKey_keyAbsent_usingMockStrategy() throws Exception {
//         setUp(LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.containsKey(99)).thenReturn(false);
//         injectMockStrategy(mockStrategy);
//         assertFalse(cache.containsKey(99), "Mocked strategy reports key absent");
//         verify(mockStrategy, times(1)).containsKey(99);
//     }

//     @Test
//     void containsKey_nullKey_strategyDoesNotStoreNull() throws Exception {
//         setUp(LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.containsKey(null)).thenReturn(false);
//         injectMockStrategy(mockStrategy);
//         assertFalse(cache.containsKey(null), "Strategy that disallows null keys should return false");
//         verify(mockStrategy, times(1)).containsKey(null);
//     }

//     @Test
//     void containsKey_strategyThrowsRuntimeException_propagates() throws Exception {
//         setUp(LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.containsKey(any())).thenThrow(new RuntimeException("boom"));
//         injectMockStrategy(mockStrategy);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.containsKey(1), "Exception from strategy must propagate unchanged");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void containsKey_keyWithNullValue_stillTrue() throws Exception {
//         setUp(LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.containsKey(7)).thenReturn(true);
//         injectMockStrategy(mockStrategy);
//         assertTrue(cache.containsKey(7), "Presence of key is independent of its value");
//     }

    @Test
    void containsKey_afterPut_returnsTrue() {
        setUp(LRUCache.StrategyType.LOCKING);
        cache.put(55, "fifty‑five");
        assertTrue(cache.containsKey(55), "Key should be present after put");
    }

    @Test
    void containsKey_afterRemove_returnsFalse() {
        setUp(LRUCache.StrategyType.LOCKING);
        cache.put(77, "seventy‑seven");
        assertTrue(cache.containsKey(77), "Pre‑condition: key present");
        cache.remove(77);
        assertFalse(cache.containsKey(77), "Key should be absent after remove");
    }

    @Test
    void containsKey_afterPutAll_returnsTrue() {
        setUp(LRUCache.StrategyType.LOCKING);
        Map<Integer, String> bulk = new HashMap<>();
        bulk.put(111, "one‑eleven");
        bulk.put(222, "two‑two‑two");
        cache.putAll(bulk);
        assertTrue(cache.containsKey(111), "Bulk‑added key must be recognised");
        assertTrue(cache.containsKey(222), "Bulk‑added key must be recognised");
    }

    @Test
    void containsKey_incompatibleKeyType_returnsFalse() {
        // Cache is typed <String, String> but we use Integer as key.
        LRUCache<String, String> stringCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        stringCache.put("alpha", "A");
        // No ClassCastException – Map implementation should simply return false.
        assertFalse(stringCache.containsKey(12345), "Incompatible key type should safely return false");
        stringCache.shutdown();
    }

    @Test
    void containsKey_afterShutdown_throwsIllegalStateException() {
        setUp(LRUCache.StrategyType.LOCKING);
        cache.put(1, "one");
        cache.shutdown();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.containsKey(1), "Operations after shutdown must fail with IllegalStateException");
        assertNotNull(ex.getMessage());
    }

    @Test
    void containsKey_nullKey_withConcurrentHashMapStrategy_throwsNPE() {
        // Threaded strategy internally uses ConcurrentHashMapNullSafe which disallows null keys.
        setUp(LRUCache.StrategyType.THREADED);
        assertThrows(NullPointerException.class, () -> cache.containsKey(null), "ConcurrentHashMap based strategy must throw NPE for null key");
    }

    @Test
    void containsKey_incompatibleKeyType_withTreeMapStrategy_throwsClassCastException() throws Exception {
        // Force the underlying strategy to be a TreeMap (which requires comparable keys).
        setUp(LRUCache.StrategyType.LOCKING);
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "A");
        // Inject the TreeMap via reflection.
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, treeMap);
        // TreeMap will attempt to compare Integer with String and throw ClassCastException.
        assertThrows(ClassCastException.class, () -> cache.containsKey(12345), "TreeMap strategy should propagate ClassCastException for incompatible key type");
    }

    @Test
    void containsKey_nullStrategyMap_throwsNPE() throws Exception {
        setUp(LRUCache.StrategyType.LOCKING);
        // Replace the strategy with null.
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.containsKey("anyKey"), "Null underlying strategy map must result in NPE");
    }
}