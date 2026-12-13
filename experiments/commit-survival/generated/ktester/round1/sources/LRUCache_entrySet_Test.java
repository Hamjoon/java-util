package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.stream.Stream;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;

class LRUCache_entrySet_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination.
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread‑pooled strategy (a no‑op for LOCKING).
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUp(LRUCache.StrategyType type) {
        // Capacity 3 is enough for the tests while still exercising eviction logic.
        cache = new LRUCache<>(3, type);
    }

    static Stream<LRUCache.StrategyType> strategyStream() {
        return strategies().stream();
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetReflectsCurrentMappings(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "entrySet size must match number of entries");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "A")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "B")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "C")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRemoveUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        // Remove the first entry via the iterator
        assertTrue(it.hasNext());
        Map.Entry<Integer, String> first = it.next();
        Integer removedKey = first.getKey();
        it.remove();
        // The cache must no longer contain the removed key
        assertFalse(cache.containsKey(removedKey));
        assertEquals(2, cache.size());
        assertEquals(2, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetIsLiveView(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Verify initial view
        assertEquals(2, entrySet.size());
        // Add a new mapping directly to the cache
        cache.put(7, "seven");
        // The previously obtained entrySet must reflect the new entry
        assertEquals(3, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(7, "seven")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void emptyCacheReturnsEmptySet(LRUCache.StrategyType strategy) {
        setUp(strategy);
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "A newly created cache should yield an empty entrySet");
        assertEquals(0, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetReflectsRemovalsViaCacheApi(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        // Remove via cache API
        cache.remove(2);
        // The view must shrink automatically
        assertEquals(2, entrySet.size());
        assertFalse(entrySet.contains(new SimpleEntry<>(2, "two")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAfterClearReturnsEmptySet(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.clear();
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "After clear() the entrySet must be empty");
        assertEquals(0, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAfterShutdownBehavesLikeNormalCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "alpha");
        cache.put(2, "beta");
        // should release resources but not invalidate the cache
        cache.shutdown();
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(2, entrySet.size());
        assertTrue(entrySet.contains(new SimpleEntry<>(1, "alpha")));
        assertTrue(entrySet.contains(new SimpleEntry<>(2, "beta")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetViewLiveRemovalViaSet(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(11, "eleven");
        cache.put(22, "twenty‑two");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // Remove via Set.remove()
        boolean removed = entrySet.remove(new SimpleEntry<>(11, "eleven"));
        assertTrue(removed, "Set.remove(entry) should succeed");
        assertFalse(cache.containsKey(11));
        assertEquals(1, cache.size());
        assertEquals(1, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAddUnsupportedThrowsException(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new SimpleEntry<>(2, "B")), "Adding directly to the entrySet must throw UnsupportedOperationException");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetEntrySetValueUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(100, "old");
        Map.Entry<Integer, String> entry = cache.entrySet().iterator().next();
        entry.setValue("new");
        assertEquals("new", cache.get(100));
        assertTrue(cache.entrySet().contains(new SimpleEntry<>(100, "new")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetIteratorSetValueUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        Iterator<Map.Entry<Integer, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(6)) {
                e.setValue("SIX");
                break;
            }
        }
        assertEquals("SIX", cache.get(6));
        assertTrue(cache.entrySet().contains(new SimpleEntry<>(6, "SIX")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetContainsSpecificEntry(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.contains(new SimpleEntry<>(2, "two")), "contains() must return true for an existing mapping");
        assertFalse(entrySet.contains(new SimpleEntry<>(4, "four")), "contains() must return false for a non‑existent mapping");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetToArrayReturnsCorrectEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Object[] array = cache.entrySet().toArray();
        assertEquals(3, array.length);
        // Convert to a Set for easier comparison
        Set<Map.Entry<Integer, String>> asSet = new HashSet<>();
        for (Object o : array) {
            @SuppressWarnings("unchecked")
            Map.Entry<Integer, String> e = (Map.Entry<Integer, String>) o;
            asSet.add(e);
        }
        assertTrue(asSet.containsAll(cache.entrySet()));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRemoveAllRemovesMultipleEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toRemove = Arrays.asList(new SimpleEntry<>(1, "A"), new SimpleEntry<>(3, "C"));
        assertTrue(entrySet.removeAll(toRemove), "removeAll should report changes");
        assertFalse(cache.containsKey(1));
        assertFalse(cache.containsKey(3));
        assertEquals(1, cache.size());
        assertEquals(1, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRetainAllKeepsOnlySpecifiedEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toRetain = Collections.singletonList(new SimpleEntry<>(20, "Y"));
        assertTrue(entrySet.retainAll(toRetain), "retainAll should report changes");
        assertEquals(1, cache.size());
        assertTrue(cache.containsKey(20));
        assertFalse(cache.containsKey(10));
        assertFalse(cache.containsKey(30));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetClearViaSetViewClearsCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        entrySet.clear();
        assertTrue(cache.isEmpty(), "Cache must be empty after clearing the entrySet view");
        assertEquals(0, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetWithNullStrategyThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        // Force the private 'strategy' field to null via reflection
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Calling entrySet() with a null internal strategy must throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetPropagatesUnderlyingMapUnsupportedOperation(LRUCache.StrategyType strategy) throws Exception {
        // Create a mock Map that throws on entrySet()
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.entrySet()).thenThrow(new UnsupportedOperationException("mock"));
        setUp(strategy);
        // Inject the mock into the cache instance
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockMap);
        assertThrows(UnsupportedOperationException.class, () -> cache.entrySet(), "Exception from underlying map.entrySet() must be propagated");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAfterShutdownThrowsIllegalState(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        cache.put(1, "A");
        cache.shutdown();
        // Simulate a strategy that becomes unusable after shutdown.
        // We'll replace it with a mock that throws IllegalStateException on entrySet().
        @SuppressWarnings("unchecked")
        Map<Integer, String> brokenMap = Mockito.mock(Map.class);
        Mockito.when(brokenMap.entrySet()).thenThrow(new IllegalStateException("cache shut down"));
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, brokenMap);
        assertThrows(IllegalStateException.class, () -> cache.entrySet(), "After shutdown, entrySet() should throw IllegalStateException");
    }
}
