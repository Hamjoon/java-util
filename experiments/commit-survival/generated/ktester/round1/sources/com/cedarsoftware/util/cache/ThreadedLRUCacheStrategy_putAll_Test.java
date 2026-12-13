package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_putAll_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Map that will be supplied to {@code putAll}.
     */
    private Map<String, Integer> sourceMap;

    @BeforeEach
    void setupBeforeEach() {
        // Capacity 5 and a short cleanup delay – the cleanup task runs in the background,
        // but the tests do not depend on it.
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
        sourceMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that each test starts with a clean state.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all cache instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<Arguments> provideNormalOperationMaps() {
        Map<String, Integer> typical = new LinkedHashMap<>();
        typical.put("a", 1);
        typical.put("b", 2);
        typical.put("c", 3);
        // Duplicate‑key scenario: later put overwrites earlier one.
        Map<String, Integer> duplicateKey = new LinkedHashMap<>();
        duplicateKey.put("x", 10);
        // last value wins
        duplicateKey.put("x", 20);
        return Stream.of(Arguments.of(typical, "Typical case – three distinct entries"), Arguments.of(duplicateKey, "Duplicate key – last value should win"));
    }

    @Test
    void putAllAddsAllEntries() {
        // given
        sourceMap.put("one", 1);
        sourceMap.put("two", 2);
        sourceMap.put("three", 3);
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(3, cache.size(), "Cache should contain three entries after putAll");
        assertEquals(1, cache.get("one"));
        assertEquals(2, cache.get("two"));
        assertEquals(3, cache.get("three"));
    }

    @Test
    void putAllOverwritesExistingKeys() {
        // given
        cache.put("alpha", 10);
        cache.put("beta", 20);
        // same key, new value
        sourceMap.put("alpha", 100);
        // new key
        sourceMap.put("gamma", 30);
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(3, cache.size(), "Cache should contain three distinct keys");
        assertEquals(100, cache.get("alpha"), "Existing key should be overwritten");
        assertEquals(20, cache.get("beta"));
        assertEquals(30, cache.get("gamma"));
    }

    @Test
    void putAllHandlesNullKeyAndValue() {
        // given
        sourceMap.put(null, 999);
        sourceMap.put("nullValue", null);
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(null), "Cache should contain a null key");
        assertEquals(999, cache.get(null));
        assertTrue(cache.containsKey("nullValue"));
        assertNull(cache.get("nullValue"));
    }

    @Test
    void putAllWithEmptyMapDoesNotChangeCache() {
        // given
        cache.put("existing", 42);
        // explicitly empty
        sourceMap.clear();
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(1, cache.size(), "Cache size should remain unchanged");
        assertEquals(42, cache.get("existing"));
    }

    @Test
    void putAllThrowsNpeWhenArgumentIsNull() {
        // given
        Map<String, Integer> nullMap = null;
        // when / then
        assertThrows(NullPointerException.class, () -> cache.putAll(nullMap));
    }

    /**
     * Map with compatible generic types (Integer → String) – verifies that
     * {@code putAll} works when the supplied map uses a different but
     * assignable key/value type.
     */
    @Test
    void putAllWithMixedKeyValueTypes() {
        // Create a cache whose generic parameters differ from the source map.
        ThreadedLRUCacheStrategy<Integer, String> intStringCache = new ThreadedLRUCacheStrategy<>(5, 50);
        Map<Integer, String> mixedMap = new LinkedHashMap<>();
        mixedMap.put(1, "one");
        mixedMap.put(2, "two");
        // when
        intStringCache.putAll(mixedMap);
        // then
        assertEquals(2, intStringCache.size());
        assertEquals("one", intStringCache.get(1));
        assertEquals("two", intStringCache.get(2));
        // clean up
        intStringCache.clear();
    }

    @Test
    void putAllAddsAllEntries_legacy() {
        // given
        sourceMap.put("one", 1);
        sourceMap.put("two", 2);
        sourceMap.put("three", 3);
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(3, cache.size(), "Cache should contain three entries after putAll");
        assertEquals(1, cache.get("one"));
        assertEquals(2, cache.get("two"));
        assertEquals(3, cache.get("three"));
    }

    @Test
    void putAllOverwritesExistingKeys_legacy() {
        // given
        cache.put("alpha", 10);
        cache.put("beta", 20);
        // same key, new value
        sourceMap.put("alpha", 100);
        // new key
        sourceMap.put("gamma", 30);
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(3, cache.size(), "Cache should contain three distinct keys");
        assertEquals(100, cache.get("alpha"), "Existing key should be overwritten");
        assertEquals(20, cache.get("beta"));
        assertEquals(30, cache.get("gamma"));
    }

    @Test
    void putAllHandlesNullKeyAndValue_legacy() {
        // given
        sourceMap.put(null, 999);
        sourceMap.put("nullValue", null);
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(null), "Cache should contain a null key");
        assertEquals(999, cache.get(null));
        assertTrue(cache.containsKey("nullValue"));
        assertNull(cache.get("nullValue"));
    }

    @Test
    void putAllWithEmptyMapDoesNotChangeCache_legacy() {
        // given
        cache.put("existing", 42);
        // explicitly empty
        sourceMap.clear();
        // when
        cache.putAll(sourceMap);
        // then
        assertEquals(1, cache.size(), "Cache size should remain unchanged");
        assertEquals(42, cache.get("existing"));
    }

    @Test
    void putAllThrowsNpeWhenArgumentIsNull_legacy() {
        // given
        Map<String, Integer> nullMap = null;
        // when / then
        assertThrows(NullPointerException.class, () -> cache.putAll(nullMap));
    }
}
