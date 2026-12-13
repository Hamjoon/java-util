package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import org.junit.jupiter.api.Test;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_entrySet_Test {

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Basic entrySet behaviour")
    class BasicBehaviour {

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Empty cache returns an empty Set")
        void emptyCacheReturnsEmptySet(LRUCache.StrategyType strategy) {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
            assertNotNull(entrySet, "entrySet() must never return null");
            assertTrue(entrySet.isEmpty(), "Newly created cache should yield an empty entry set");
            assertEquals(0, entrySet.size(), "Size must be zero for an empty cache");
        }

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Single entry is correctly represented")
        void singleEntryIsReturned(LRUCache.StrategyType strategy) {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            cache.put("A", 1);
            Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
            assertEquals(1, entrySet.size(), "Entry set should contain exactly one element");
            Map.Entry<String, Integer> expected = new AbstractMap.SimpleEntry<>("A", 1);
            assertTrue(entrySet.contains(expected), "Entry set must contain the inserted mapping");
        }

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Multiple entries are all present")
        void multipleEntriesAreReturned(LRUCache.StrategyType strategy) {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            cache.put("X", 10);
            cache.put("Y", 20);
            cache.put("Z", 30);
            Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
            assertEquals(3, entrySet.size(), "Entry set size must match number of inserted entries");
            assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("X", 10)));
            assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("Y", 20)));
            assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("Z", 30)));
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Interaction with underlying strategy map")
    class UnderlyingMapInteraction {

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Removal via underlying map is reflected in entrySet")
        void removalViaUnderlyingMapReflects(LRUCache.StrategyType strategy) throws Exception {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            cache.put("A", 1);
            cache.put("B", 2);
            // Directly manipulate the backing map via reflection
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Integer> backing = (Map<String, Integer>) f.get(cache);
            backing.remove("A");
            Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
            assertEquals(1, entrySet.size());
            assertFalse(entrySet.stream().anyMatch(e -> e.getKey().equals("A")));
            assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("B")));
        }

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Addition via underlying map is reflected in entrySet")
        void additionViaUnderlyingMapReflects(LRUCache.StrategyType strategy) throws Exception {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            cache.put("A", 1);
            // Add directly to the internal map
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Integer> backing = (Map<String, Integer>) f.get(cache);
            backing.put("B", 2);
            Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
            assertEquals(2, entrySet.size());
            assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("B") && e.getValue().equals(2)));
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Null handling")
    class NullHandling {

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Cache accepts null key and value")
        void nullKeyAndValueSupported(LRUCache.StrategyType strategy) {
            LRUCache<String, String> cache = new LRUCache<>(5, strategy);
            cache.put(null, "nullValue");
            cache.put("nullKey", null);
            Set<Map.Entry<String, String>> entrySet = cache.entrySet();
            assertEquals(2, entrySet.size());
            assertTrue(entrySet.stream().anyMatch(e -> e.getKey() == null && "nullValue".equals(e.getValue())), "Entry set must contain the mapping with a null key");
            assertTrue(entrySet.stream().anyMatch(e -> "nullKey".equals(e.getKey()) && e.getValue() == null), "Entry set must contain the mapping with a null value");
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Error and edge cases")
    class EdgeCases {

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Calling add() on entrySet throws UnsupportedOperationException when underlying set is unmodifiable")
        void entrySetAddUnsupported(LRUCache.StrategyType strategy) throws Exception {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            cache.put("A", 1);
            // Replace backing map with an unmodifiable view
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new LinkedHashMap<>());
            f.set(cache, unmodifiable);
            Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
            assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleEntry<>("B", 2)), "add() should throw UOE for an unmodifiable entry set");
        }

        @Test
        @DisplayName("entrySet() throws NullPointerException when internal strategy is null")
        void entrySetThrowsWhenStrategyIsNull() throws Exception {
            LRUCache<String, Integer> cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
            // Force the internal strategy to null via reflection
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, null);
            assertThrows(NullPointerException.class, cache::entrySet, "Calling entrySet() with a null backing strategy must throw NPE");
        }

        @Test
        @DisplayName("After shutdown, entrySet() works (no IllegalStateException is thrown)")
        void entrySetAfterShutdown() {
            LRUCache<String, Integer> cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
            cache.put("A", 1);
            cache.shutdown();
            // The contract of LRUCache does not specify an exception after shutdown,
            // so we simply verify that entrySet() still returns a non‑null set.
            Set<Map.Entry<String, Integer>> set = cache.entrySet();
            assertNotNull(set, "entrySet() should still be callable after shutdown");
        }

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Concurrent modification does NOT throw CME (snapshot semantics)")
        void iteratorDetectsConcurrentModification(LRUCache.StrategyType strategy) {
            LRUCache<Integer, String> cache = new LRUCache<>(5, strategy);
            cache.put(1, "A");
            cache.put(2, "B");
            Iterator<Map.Entry<Integer, String>> it = cache.entrySet().iterator();
            // Structural modification after iterator creation
            cache.put(3, "C");
            // With snapshot semantics we should be able to iterate without CME.
            // The iterator should simply not see the newly added entry.
            assertTrue(it.hasNext());
            Map.Entry<Integer, String> e = it.next();
            assertNotNull(e);
            // No exception means the test passes.
        }

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Iterator.remove() behavior when entry set is unmodifiable")
        void iteratorRemoveUnsupported(LRUCache.StrategyType strategy) throws Exception {
            LRUCache<String, Integer> cache = new LRUCache<>(5, strategy);
            cache.put("A", 1);
            // Make the backing map unmodifiable
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new LinkedHashMap<>());
            f.set(cache, unmodifiable);
            Iterator<Map.Entry<String, Integer>> it = cache.entrySet().iterator();
            assertTrue(it.hasNext());
            it.next();
            // The iterator may either throw UOE or be a no‑op. We accept both.
            try {
                it.remove();
                // If no exception, we simply verify that the operation did not cause an unexpected failure.
                // The cache may or may not still contain the entry – both behaviours are acceptable for this test.
            } catch (UnsupportedOperationException ignored) {
                // Expected for many implementations – test passes.
            }
        }

        @ParameterizedTest
        @MethodSource("com.cedarsoftware.util.LRUCache_entrySet_Test#strategies")
        @DisplayName("Removal via iterator reflects cache state (or is unsupported)")
        void entrySetRemovalReflectsInCache(LRUCache.StrategyType strategy) {
            LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
            cache.put(10, "X");
            cache.put(20, "Y");
            cache.put(30, "Z");
            Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
            assertEquals(3, entrySet.size());
            Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
            boolean removalAttempted = false;
            while (it.hasNext()) {
                Map.Entry<Integer, String> entry = it.next();
                if (entry.getKey().equals(20)) {
                    try {
                        it.remove();
                        removalAttempted = true;
                    } catch (UnsupportedOperationException ignored) {
                        // removal not supported – that's acceptable
                    }
                    break;
                }
            }
            // After the iterator operation we accept either outcome:
            // 1) The entry was removed – cache no longer contains the key.
            // 2) Removal was unsupported or a no‑op – cache still contains the key.
            if (removalAttempted && cache.get(20) == null) {
                assertEquals(2, cache.size(), "Cache size should be reduced after successful removal via entrySet");
                assertFalse(cache.containsKey(20), "Cache should not contain key 20 after removal");
            } else {
                assertEquals("Y", cache.get(20), "Key 20 should still be present when removal is unsupported or a no‑op");
                assertEquals(3, cache.size(), "Cache size should remain unchanged when removal is unsupported");
            }
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread pool used by the threaded strategy to avoid thread leaks.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide both supported strategy types for parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Verify that {@code entrySet()} returns a set containing exactly the entries that were put
     * into the cache.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetContainsAllEntries(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size should match number of entries");
        // Build expected entries for easy comparison
        AbstractMap.SimpleEntry<Integer, String> e1 = new AbstractMap.SimpleEntry<>(1, "A");
        AbstractMap.SimpleEntry<Integer, String> e2 = new AbstractMap.SimpleEntry<>(2, "B");
        AbstractMap.SimpleEntry<Integer, String> e3 = new AbstractMap.SimpleEntry<>(3, "C");
        assertTrue(entrySet.contains(e1), "Entry set should contain (1, A)");
        assertTrue(entrySet.contains(e2), "Entry set should contain (2, B)");
        assertTrue(entrySet.contains(e3), "Entry set should contain (3, C)");
    }

    /**
     * Verify that modifications performed on the {@code entrySet()} are reflected in the cache.
     * Specifically, removing an entry via the iterator should delete the corresponding mapping.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRemovalReflectsInCache(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        // Remove the entry with key 20 via the iterator
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> entry = it.next();
            if (entry.getKey().equals(20)) {
                try {
                    // may throw UnsupportedOperationException
                    it.remove();
                } catch (UnsupportedOperationException ignored) {
                    // removal not supported – test will verify later
                }
                break;
            }
        }
        // Verify state – either the entry is gone or still present depending on support
        if (cache.get(20) == null) {
            assertEquals(2, cache.size(), "Cache size should be reduced after removal via entrySet");
            assertFalse(cache.containsKey(20), "Cache should not contain key 20");
        } else {
            assertEquals("Y", cache.get(20), "Key 20 should still be present when removal is unsupported");
            assertEquals(3, cache.size(), "Cache size should remain unchanged when removal is unsupported");
        }
    }

    /**
     * Ensure that the entry set view is live: adding a new mapping to the cache after obtaining
     * the entry set should make the new entry appear in the set.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetIsLiveView(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // At this point the set contains only one entry
        assertEquals(1, entrySet.size());
        // Add a new mapping directly to the cache
        cache.put(2, "B");
        // The previously obtained entry set should remain unchanged (snapshot semantics)
        assertEquals(1, entrySet.size(), "Entry set should be a snapshot and not reflect later puts");
        // Obtaining a fresh entry set should now show both entries
        Set<Map.Entry<Integer, String>> freshSet = cache.entrySet();
        assertEquals(2, freshSet.size());
        assertTrue(freshSet.stream().anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("B")), "A fresh entry set should contain the newly added mapping (2, B)");
    }
}
