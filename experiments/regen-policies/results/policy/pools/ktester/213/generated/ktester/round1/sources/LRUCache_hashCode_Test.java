package com.cedarsoftware.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.Objects;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Arrays;
import java.lang.reflect.Field;
// import static com.cedarsoftware.util.convert.MapConversions.V;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LRUCache_hashCode_Test {

    private LRUCache<Integer, String> cache;

    /**
     * A map that always returns the constant hash code 12345 regardless of its
     * contents.
     */
    private static class ConstantHashMap<K, V> extends HashMap<K, V> {

        @Override
        public int hashCode() {
            return 12345;
        }
    }

    /**
     * A map whose {@code hashCode()} throws a supplied runtime exception.
     */
    private static class ThrowingMap<K, V> extends HashMap<K, V> {

        private final RuntimeException toThrow;

        ThrowingMap(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public int hashCode() {
            throw toThrow;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required but keeps the
        // test class tidy.
        cache = null;
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUpCache(LRUCache.StrategyType strategy) {
        // Capacity 5 is sufficient for the scenarios below.
        cache = new LRUCache<>(5, strategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_isConsistentForIdenticalState(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode should be stable for an unchanged cache");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_changesWhenCacheIsModified(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        int emptyHash = cache.hashCode();
        cache.put(1, "A");
        int afterOnePut = cache.hashCode();
        assertNotEquals(emptyHash, afterOnePut, "hashCode should change after adding an entry");
        cache.put(2, "B");
        int afterSecondPut = cache.hashCode();
        assertNotEquals(afterOnePut, afterSecondPut, "hashCode should change after adding a second entry");
        cache.remove(1);
        int afterRemove = cache.hashCode();
        assertNotEquals(afterSecondPut, afterRemove, "hashCode should change after removing an entry");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_isEqualForEqualCaches(LRUCache.StrategyType strategy) {
        // First cache
        LRUCache<Integer, String> cache1 = new LRUCache<>(5, strategy);
        cache1.put(1, "A");
        cache1.put(2, "B");
        cache1.put(3, "C");
        // Second cache – same entries, same order of insertion
        LRUCache<Integer, String> cache2 = new LRUCache<>(5, strategy);
        cache2.put(1, "A");
        cache2.put(2, "B");
        cache2.put(3, "C");
        // Verify that equals() reports true (the class already implements it)
        assertTrue(cache1.equals(cache2), "Two caches with identical content should be equal");
        // Consequently, their hashCodes must also be equal.
        assertEquals(cache1.hashCode(), cache2.hashCode(), "Equal caches must have the same hashCode");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_ofEmptyCacheMatchesUnderlyingMap(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        // An empty Java Map (e.g., HashMap) has a hashCode of 0.
        // The LRUCache delegates to its internal strategy map, so we expect 0.
        assertEquals(0, cache.hashCode(), "Empty LRUCache should have hashCode 0 as per Map contract");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_considersNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(null, null);
        int hashWithNull = cache.hashCode();
        cache.put(1, "A");
        int hashWithAdditional = cache.hashCode();
        assertNotEquals(hashWithNull, hashWithAdditional, "hashCode must reflect the presence of additional entries, even when nulls are involved");
    }

    /**
     * Replaces the internal {@code strategy} map of the given {@code LRUCache}
     * instance with {@code newStrategy}.  The method removes the {@code final}
     * modifier via reflection so that the field can be reassigned.
     */
    @SuppressWarnings("unchecked")
    private static void replaceStrategy(LRUCache<?, ?> cache, Map<?, ?> newStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        // Directly set the field – this works even if the field is declared final
        // on recent JDKs (the reflective write bypasses the final modifier).
        f.set(cache, newStrategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_delegatesToUnderlyingEmptyMap(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> emptyMap = new HashMap<>();
        replaceStrategy(cache, emptyMap);
        assertEquals(emptyMap.hashCode(), cache.hashCode(), "hashCode should delegate to the underlying empty map");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_delegatesToUnderlyingMapWithEntries(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> backing = new HashMap<>();
        backing.put(1, "A");
        backing.put(2, "B");
        backing.put(3, "C");
        replaceStrategy(cache, backing);
        assertEquals(backing.hashCode(), cache.hashCode(), "hashCode should equal the hashCode of the underlying map with entries");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_delegatesToCustomMapWithConstantHash(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> constantMap = new ConstantHashMap<>();
        replaceStrategy(cache, constantMap);
        assertEquals(12345, cache.hashCode(), "hashCode should return the constant value defined by the custom map");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_reflectsUnderlyingMapMutation(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> mutable = new HashMap<>();
        replaceStrategy(cache, mutable);
        // should be 0 for empty map
        int initial = cache.hashCode();
        mutable.put(99, "Z");
        int afterMutation = cache.hashCode();
        assertNotEquals(initial, afterMutation, "hashCode must reflect mutations performed directly on the underlying map");
        assertEquals(mutable.hashCode(), afterMutation, "hashCode after mutation must equal the underlying map's hashCode");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_throwsWhenStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        // Replace with null
        replaceStrategy(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode() with a null internal strategy should throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_propagatesIllegalStateException(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> throwing = new ThrowingMap<>(new IllegalStateException("boom"));
        replaceStrategy(cache, throwing);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::hashCode, "IllegalStateException from underlying map must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_propagatesUnsupportedOperationException(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> throwing = new ThrowingMap<>(new UnsupportedOperationException("not supported"));
        replaceStrategy(cache, throwing);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, cache::hashCode, "UnsupportedOperationException from underlying map must be propagated");
        assertEquals("not supported", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void hashCode_propagatesConcurrentModificationException(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        Map<Integer, String> throwing = new ThrowingMap<>(new ConcurrentModificationException("concurrent"));
        replaceStrategy(cache, throwing);
        ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, cache::hashCode, "ConcurrentModificationException from underlying map must be propagated");
        assertEquals("concurrent", ex.getMessage());
    }
}
