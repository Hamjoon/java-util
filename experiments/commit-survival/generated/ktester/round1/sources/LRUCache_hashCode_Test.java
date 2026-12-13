package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_hashCode_Test {

    private LRUCache<Integer, String> cache;

    private static final int CAPACITY = 5;

    @BeforeEach
    void setupBeforeEach() {
        // Use the LOCKING strategy – it is deterministic and does not spawn background threads.
        cache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // The threaded strategy holds a static executor that must be shut down.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Uses reflection to replace the private {@code strategy} field of the given cache.
     *
     * @param target the LRUCache whose strategy should be replaced
     * @param newStrategy the map to set as the new strategy (may be {@code null})
     */
    private static void setStrategy(LRUCache<?, ?> target, Map<?, ?> newStrategy) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(target, newStrategy);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set strategy via reflection", e);
        }
    }

    @Test
    void hashCode_isNonZeroWhenCacheIsNotEmpty() {
        cache.put(1, "one");
        cache.put(2, "two");
        int hash = cache.hashCode();
        assertNotEquals(0, hash, "hashCode should not be zero for a non‑empty cache");
    }

    @Test
    void hashCode_matchesStandardMapHashCodeForSameEntries() {
        cache.put(10, "ten");
        cache.put(20, "twenty");
        // Build a plain HashMap with the same entries.
        Map<Integer, String> reference = new HashMap<>();
        reference.put(10, "ten");
        reference.put(20, "twenty");
        assertEquals(reference.hashCode(), cache.hashCode(), "LRUCache.hashCode() should delegate to the underlying map's hashCode");
    }

    @Test
    void hashCodeChangesWhenCacheContentChanges() {
        cache.put(1, "A");
        int hash1 = cache.hashCode();
        cache.put(2, "B");
        int hash2 = cache.hashCode();
        assertNotEquals(hash1, hash2, "hashCode must change after mutating the cache");
    }

    @Test
    void hashCodeConsidersNullKeyAndNullValue() {
        cache.put(null, null);
        cache.put(1, null);
        cache.put(null, "value");
        // Build a reference map with identical entries.
        Map<Integer, String> reference = new HashMap<>();
        reference.put(null, "value");
        reference.put(1, null);
        // the last put overwrites the previous null key entry
        reference.put(null, null);
        // After the two puts with a null key, the value should be "value".
        assertEquals(reference.hashCode(), cache.hashCode(), "hashCode must correctly handle null keys and values");
    }

    @Test
    void equalCachesProduceEqualHashCodes() {
        LRUCache<Integer, String> cacheA = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        LRUCache<Integer, String> cacheB = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        cacheA.put(5, "five");
        cacheA.put(6, "six");
        cacheB.put(5, "five");
        cacheB.put(6, "six");
        assertEquals(cacheA, cacheB, "Caches with identical entries should be equal");
        assertEquals(cacheA.hashCode(), cacheB.hashCode(), "Equal caches must have identical hashCode values");
    }

    @Test
    void hashCodeIsStableAcrossMultipleCallsWhenCacheIsUnchanged() {
        cache.put(100, "hundred");
        int first = cache.hashCode();
        int second = cache.hashCode();
        int third = cache.hashCode();
        assertEquals(first, second, "Repeated hashCode calls must return the same value");
        assertEquals(second, third, "Repeated hashCode calls must return the same value");
    }

    @Test
    void hashCode_delegatesToEmptyBackingMap() {
        // The default LOCKING strategy creates an empty map.
        // empty HashMap hashCode is 0
        int expected = new HashMap<>().hashCode();
        assertEquals(expected, cache.hashCode(), "hashCode should equal the hashCode of an empty backing map (0)");
    }

    @Test
    void hashCode_delegatesToPrePopulatedBackingMap() {
        // Use a cache whose generic types match the pre‑populated map.
        LRUCache<String, Integer> localCache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        Map<String, Integer> prepopulated = new HashMap<>();
        prepopulated.put("a", 1);
        prepopulated.put("b", 2);
        // Inject the pre‑populated map as the strategy.
        setStrategy(localCache, prepopulated);
        assertEquals(prepopulated.hashCode(), localCache.hashCode(), "hashCode must delegate to the injected backing map's hashCode");
    }

    @Test
    void hashCode_changesAfterAddingEntry() {
        // Use a cache with matching generic types.
        LRUCache<String, Integer> localCache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        Map<String, Integer> backing = new HashMap<>();
        setStrategy(localCache, backing);
        int before = localCache.hashCode();
        // Add an entry via the cache API (which mutates the backing map).
        localCache.put("x", 10);
        int after = localCache.hashCode();
        assertNotEquals(before, after, "hashCode should change after adding a new entry");
        assertEquals(backing.hashCode(), after, "hashCode must match the backing map after mutation");
    }

    @Test
    void hashCode_changesAfterRemovingEntry() {
        // Use a cache with matching generic types.
        LRUCache<String, Integer> localCache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        Map<String, Integer> backing = new HashMap<>();
        backing.put("k", 5);
        setStrategy(localCache, backing);
        int before = localCache.hashCode();
        // Remove via cache API.
        localCache.remove("k");
        int after = localCache.hashCode();
        assertNotEquals(before, after, "hashCode should change after removing an entry");
        assertEquals(backing.hashCode(), after, "hashCode must reflect the updated backing map");
    }

    @Test
    void hashCode_delegatesToThreadedStrategy() {
        // Construct a cache that uses the Threaded strategy.
        LRUCache<String, Integer> threadedCache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.THREADED);
        threadedCache.put("one", 1);
        threadedCache.put("two", 2);
        // The underlying strategy implements Map, so we can obtain its hashCode directly.
        // Use reflection to fetch the strategy for comparison.
        Map<?, ?> strategy;
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            strategy = (Map<?, ?>) f.get(threadedCache);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(strategy.hashCode(), threadedCache.hashCode(), "hashCode should delegate to ThreadedLRUCacheStrategy's hashCode");
    }

    @Test
    void hashCode_delegatesToLockingStrategy() {
        // The cache created in @BeforeEach already uses the LOCKING strategy.
        LRUCache<String, Integer> localCache = new LRUCache<>(CAPACITY, LRUCache.StrategyType.LOCKING);
        localCache.put("alpha", 100);
        localCache.put("beta", 200);
        // Retrieve the internal strategy for verification.
        Map<?, ?> strategy;
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            strategy = (Map<?, ?>) f.get(localCache);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertTrue(strategy instanceof LockingLRUCacheStrategy, "Underlying strategy should be an instance of LockingLRUCacheStrategy");
        assertEquals(strategy.hashCode(), localCache.hashCode(), "hashCode must delegate to LockingLRUCacheStrategy's hashCode");
    }

    @Test
    void hashCode_throwsNPEWhenStrategyIsNull() throws Exception {
        // Nullify the private strategy field.
        setStrategy(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode when strategy is null should throw NullPointerException");
    }

    @Test
    void hashCode_propagatesIllegalStateExceptionFromStrategy(@Mock Map<Integer, String> mockMap) {
        when(mockMap.hashCode()).thenThrow(new IllegalStateException("boom"));
        setStrategy(cache, mockMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::hashCode, "hashCode must propagate IllegalStateException from underlying map");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void hashCode_propagatesUnsupportedOperationExceptionFromStrategy(@Mock Map<Integer, String> mockMap) {
        when(mockMap.hashCode()).thenThrow(new UnsupportedOperationException("not supported"));
        setStrategy(cache, mockMap);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, cache::hashCode, "hashCode must propagate UnsupportedOperationException from underlying map");
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void hashCode_propagatesConcurrentModificationExceptionFromStrategy(@Mock Map<Integer, String> mockMap) {
        when(mockMap.hashCode()).thenThrow(new ConcurrentModificationException("concurrent"));
        setStrategy(cache, mockMap);
        ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, cache::hashCode, "hashCode must propagate ConcurrentModificationException from underlying map");
        assertEquals("concurrent", ex.getMessage());
    }
}
