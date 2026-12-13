package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_putAll_Test {

    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Default cache used by non‑parameterized tests.
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache – helps the GC in long test runs.
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Helper for the parameterized tests – supplies the two strategy
     *  types supported by LRUCache.
     *  -----------------------------------------------------------------
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Utility that replaces the private {@code strategy} field of an
     * {@link LRUCache} instance with a supplied {@link Map} (often a
     * Mockito mock).  This allows us to force exceptional behaviour
     * from the underlying strategy without relying on its concrete
     * implementation.
     */
    private static void injectStrategy(LRUCache<?, ?> cache, Map<?, ?> mockStrategy) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, mockStrategy);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mock strategy", e);
        }
    }

    /**
     * -----------------------------------------------------------------
     *  1️⃣  Basic putAll – verifies that all entries from the supplied
     *      map are present after the call.
     *  -----------------------------------------------------------------
     */
    @Test
    void testPutAllAddsAllEntries() {
        // given
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        // when
        cache.putAll(source);
        // then
        assertEquals(3, cache.size(), "Cache size should match source map size");
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
        assertEquals("C", cache.get(3));
    }

    /**
     * -----------------------------------------------------------------
     *  2️⃣  putAll with overlapping keys – existing entries must be
     *      overwritten by the values from the incoming map.
     *  -----------------------------------------------------------------
     */
    @Test
    void testPutAllOverridesExistingEntries() {
        // given
        cache.put(1, "old");
        cache.put(2, "oldB");
        Map<Integer, String> source = new HashMap<>();
        // same key, different value
        source.put(1, "newA");
        // brand‑new key
        source.put(3, "C");
        // when
        cache.putAll(source);
        // then
        assertEquals(3, cache.size());
        assertEquals("newA", cache.get(1), "Value for key 1 should be overwritten");
        assertEquals("oldB", cache.get(2), "Unchanged entry must stay the same");
        assertEquals("C", cache.get(3));
    }

    /**
     * -----------------------------------------------------------------
     *  3️⃣  putAll with null key/value – the cache supports null keys and
     *      values, so they must survive the operation.
     *  -----------------------------------------------------------------
     */
    @Test
    void testPutAllHandlesNullKeyAndValue() {
        // given
        Map<Integer, String> source = new HashMap<>();
        source.put(null, null);
        source.put(1, null);
        source.put(null, "valueForNullKey");
        // when
        cache.putAll(source);
        // then
        assertEquals(2, cache.size(), "Two distinct keys (null and 1) should be stored");
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue("valueForNullKey"));
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsValue(null));
        assertEquals("valueForNullKey", cache.get(null));
        assertNull(cache.get(1));
    }

    /**
     * -----------------------------------------------------------------
     *  4️⃣  Parameterized test – run the same putAll scenarios against both
     *      strategy implementations to guarantee identical behaviour.
     *  -----------------------------------------------------------------
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllAcrossAllStrategies(LRUCache.StrategyType strategy) {
        // given – a fresh cache for the supplied strategy
        LRUCache<Integer, String> stratCache = new LRUCache<>(4, strategy);
        Map<Integer, String> source = new LinkedHashMap<>();
        source.put(10, "X");
        source.put(20, "Y");
        // when
        stratCache.putAll(source);
        // then
        assertEquals(2, stratCache.size());
        assertEquals("X", stratCache.get(10));
        assertEquals("Y", stratCache.get(20));
        // mutate source and call putAll again to ensure overwriting works
        source.put(10, "Z");
        source.put(30, "W");
        stratCache.putAll(source);
        assertEquals(3, stratCache.size());
        assertEquals("Z", stratCache.get(10), "Existing key should be updated");
        assertEquals("Y", stratCache.get(20), "Unchanged key should stay the same");
        assertEquals("W", stratCache.get(30));
    }

    /* -----------------------------------------------------------------
     *  5️⃣  Null Input – putAll(null) must throw NullPointerException.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllNullMapThrowsNullPointerException() {
        // Prepare a mock strategy that throws NPE when called with null.
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        doThrow(new NullPointerException()).when(mockStrategy).putAll(null);
        // inject the mock into the cache
        injectStrategy(cache, mockStrategy);
        // verify that the exception propagates
        assertThrows(NullPointerException.class, () -> cache.putAll(null));
    }

    /* -----------------------------------------------------------------
     *  6️⃣  Empty Map – cache should stay unchanged.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllEmptyMapLeavesCacheUnchanged() {
        // given: cache already contains two entries
        cache.put(1, "one");
        cache.put(2, "two");
        int originalSize = cache.size();
        // when
        cache.putAll(Collections.emptyMap());
        // then
        assertEquals(originalSize, cache.size(), "Size must stay unchanged");
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
    }

    /* -----------------------------------------------------------------
     *  7️⃣  Add New Entries – cache initially empty.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllAddsNewEntriesToEmptyCache() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "value1");
        source.put(2, "value2");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("value1", cache.get(1));
        assertEquals("value2", cache.get(2));
    }

    /* -----------------------------------------------------------------
     *  8️⃣  Overwrite Existing Keys – mix of existing and new keys.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllOverwriteExistingKeys() {
        // pre‑populate
        cache.put(1, "value1");
        cache.put(2, "value2");
        Map<Integer, String> source = new HashMap<>();
        // overwrite
        source.put(1, "newValue1");
        // new
        source.put(3, "value3");
        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals("newValue1", cache.get(1));
        assertEquals("value2", cache.get(2));
        assertEquals("value3", cache.get(3));
    }

    /* -----------------------------------------------------------------
     *  9️⃣  Null Key or Value – underlying strategy throws NPE.
     *       We simulate this with a mock because the real strategy
     *       accepts nulls.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllNullKeyOrValuePropagatesException() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        Map<Integer, String> badMap = new HashMap<>();
        badMap.put(null, "value");
        doThrow(new NullPointerException()).when(mockStrategy).putAll(badMap);
        injectStrategy(cache, mockStrategy);
        assertThrows(NullPointerException.class, () -> cache.putAll(badMap));
    }

    /* -----------------------------------------------------------------
     *  🔟  Capacity Eviction – when cache is full, LRU entries are evicted.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllTriggersEvictionWhenAtCapacity() {
        // capacity = 3, fill it
        LRUCache<Integer, String> smallCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        // LRU order: 1
        smallCache.put(1, "A");
        // 1,2
        smallCache.put(2, "B");
        // 1,2,3 (3 is most recent)
        smallCache.put(3, "C");
        // now add two new entries via putAll – should evict 1 and 2
        Map<Integer, String> incoming = new LinkedHashMap<>();
        incoming.put(4, "D");
        incoming.put(5, "E");
        smallCache.putAll(incoming);
        // after eviction cache must contain 3,4,5 (size = capacity)
        assertEquals(3, smallCache.size());
        assertTrue(smallCache.containsKey(3));
        assertTrue(smallCache.containsKey(4));
        assertTrue(smallCache.containsKey(5));
        assertFalse(smallCache.containsKey(1));
        assertFalse(smallCache.containsKey(2));
    }

    /* -----------------------------------------------------------------
     *  11️⃣  Unmodifiable Map – underlying strategy throws
     *        UnsupportedOperationException.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllWithUnmodifiableMapPropagatesUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        Map<Integer, String> unmod = Collections.unmodifiableMap(Map.of(1, "A"));
        doThrow(new UnsupportedOperationException()).when(mockStrategy).putAll(unmod);
        injectStrategy(cache, mockStrategy);
        assertThrows(UnsupportedOperationException.class, () -> cache.putAll(unmod));
    }

    /* -----------------------------------------------------------------
     *  12️⃣  No Size Change When Same Entries – putAll with identical map.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllWithSameEntriesDoesNotChangeSize() {
        cache.put(1, "one");
        cache.put(2, "two");
        int originalSize = cache.size();
        Map<Integer, String> same = new HashMap<>();
        same.put(1, "one");
        same.put(2, "two");
        cache.putAll(same);
        assertEquals(originalSize, cache.size());
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
    }

    /* -----------------------------------------------------------------
     *  13️⃣  PutAll With Self Reference – should reject self‑reference.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllSelfReferenceThrowsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        // Simulate defensive check in strategy
        doThrow(new IllegalArgumentException()).when(mockStrategy).putAll(cache);
        injectStrategy(cache, mockStrategy);
        assertThrows(IllegalArgumentException.class, () -> cache.putAll(cache));
    }

    /* -----------------------------------------------------------------
     *  14️⃣  Large Map Over Capacity – only most recent entries survive.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllLargeMapOverCapacityKeepsMostRecent() {
        LRUCache<Integer, String> capCache = new LRUCache<>(4, LRUCache.StrategyType.LOCKING);
        // fill partially
        capCache.put(1, "v1");
        capCache.put(2, "v2");
        // cache currently [1,2,3] (3 most recent)
        capCache.put(3, "v3");
        // map with six entries, insertion order matters
        LinkedHashMap<Integer, String> big = new LinkedHashMap<>();
        big.put(1, "v1");
        big.put(2, "v2");
        big.put(3, "v3");
        big.put(4, "v4");
        big.put(5, "v5");
        big.put(6, "v6");
        capCache.putAll(big);
        // after putAll only the 4 most recent (3,4,5,6) should remain
        assertEquals(4, capCache.size());
        assertTrue(capCache.containsKey(3));
        assertTrue(capCache.containsKey(4));
        assertTrue(capCache.containsKey(5));
        assertTrue(capCache.containsKey(6));
        assertFalse(capCache.containsKey(1));
        assertFalse(capCache.containsKey(2));
    }

    /* -----------------------------------------------------------------
     *  15️⃣  Incompatible Key Type – expect ClassCastException.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllIncompatibleKeyTypeThrowsClassCastException() {
        LRUCache<String, String> stringCache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map mockStrategy = mock(Map.class);
        // raw map with an Integer key (wrong type)
        Map badMap = Map.of(1, "one");
        // force the mock to throw when called with the bad map
        doThrow(new ClassCastException()).when(mockStrategy).putAll(badMap);
        injectStrategy(stringCache, mockStrategy);
        assertThrows(ClassCastException.class, () -> stringCache.putAll(badMap));
    }

    /* -----------------------------------------------------------------
     *  16️⃣  Incompatible Value Type – expect ClassCastException.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllIncompatibleValueTypeThrowsClassCastException() {
        LRUCache<String, String> stringCache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map mockStrategy = mock(Map.class);
        // raw map with an Integer value (wrong type)
        Map badMap = Map.of("key", 123);
        doThrow(new ClassCastException()).when(mockStrategy).putAll(badMap);
        injectStrategy(stringCache, mockStrategy);
        assertThrows(ClassCastException.class, () -> stringCache.putAll(badMap));
    }

    /* -----------------------------------------------------------------
     *  17️⃣  Concurrent Modification – map that throws during iteration.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllConcurrentModificationException() {
        // custom map that throws CME when its entrySet iterator is used
        Map<Integer, String> concurrentMap = new AbstractMap<>() {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<Integer, String>> iterator() {
                        return new Iterator<>() {

                            @Override
                            public boolean hasNext() {
                                return true;
                            }

                            @Override
                            public Entry<Integer, String> next() {
                                throw new ConcurrentModificationException();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }
        };
        // Using a real cache – the exception will bubble up from the iteration
        assertThrows(ConcurrentModificationException.class, () -> cache.putAll(concurrentMap));
    }

    /* -----------------------------------------------------------------
     *  18️⃣  Read‑Only Strategy – underlying map is unmodifiable.
     *  ----------------------------------------------------------------- */
    @Test
    void testPutAllReadOnlyStrategyThrowsUnsupportedOperationException() {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        Map<Integer, String> source = Map.of(1, "A", 2, "B");
        doThrow(new UnsupportedOperationException()).when(mockStrategy).putAll(source);
        injectStrategy(cache, mockStrategy);
        assertThrows(UnsupportedOperationException.class, () -> cache.putAll(source));
    }
}
