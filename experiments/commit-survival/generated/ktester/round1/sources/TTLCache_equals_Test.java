package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TTLCacheEqualsTest {

    private TTLCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a reasonably long TTL so that entries do not disappear during the test
        cache = new TTLCache<>(10_000, -1);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    private static Stream<Arguments> additionalEqualityProvider() {
        // Base cache contains 1->A, 2->B, 3->C
        Map<Integer, String> otherTTLCacheSame = new TTLCache<>(10_000, -1);
        otherTTLCacheSame.put(1, "A");
        otherTTLCacheSame.put(2, "B");
        otherTTLCacheSame.put(3, "C");

        Map<Integer, String> otherTTLCacheDifferent = new TTLCache<>(10_000, -1);
        otherTTLCacheDifferent.put(1, "A");
        otherTTLCacheDifferent.put(2, "B");
        otherTTLCacheDifferent.put(3, "Z");

        TTLCache<Integer, String> emptyTTLCache = new TTLCache<>(10_000, -1);
        Map<Integer, String> emptyHashMap = new HashMap<>();

        Map<Integer, String> hashMapWithNullKeyAndValueSame = new HashMap<>();
        hashMapWithNullKeyAndValueSame.put(null, null);

        TTLCache<Integer, String> cacheWithNull = new TTLCache<>(10_000, -1);
        cacheWithNull.put(null, null);

        Map<Integer, String> hashMapWithNullKeyAndValueDifferent = new HashMap<>();
        hashMapWithNullKeyAndValueDifferent.put(null, "notNull");

        Map<Integer, String> unmodifiableMapSame = Collections.unmodifiableMap(new HashMap<>() {{
            put(1, "A");
            put(2, "B");
            put(3, "C");
        }});

        Map<Integer, String> concurrentHashMapSame = new ConcurrentHashMap<>() {{
            put(1, "A");
            put(2, "B");
            put(3, "C");
        }};

        Map<Integer, String> hashMapWithExtraEntry = new HashMap<>() {{
            put(1, "A");
            put(2, "B");
            put(3, "C");
            put(4, "D");
        }};

        Map<Integer, String> hashMapSameSizeDifferentValues = new HashMap<>() {{
            put(1, "A");
            put(2, "X");
            put(3, "C");
        }};

        return Stream.of(
                Arguments.of("Other TTLCache with identical entries", otherTTLCacheSame, true),
                Arguments.of("Other TTLCache with different entries", otherTTLCacheDifferent, false),
                Arguments.of("Empty TTLCache compared to empty TTLCache", emptyTTLCache, true),
                Arguments.of("Empty TTLCache compared to empty HashMap", emptyHashMap, true),
                Arguments.of("Cache with null key/value vs HashMap with same null entry", cacheWithNull, true),
                Arguments.of("Cache with null key/value vs HashMap with different null entry", cacheWithNull, false),
                Arguments.of("UnmodifiableMap with same entries", unmodifiableMapSame, true),
                Arguments.of("ConcurrentHashMap with same entries", concurrentHashMapSame, true),
                Arguments.of("HashMap with extra entry", hashMapWithExtraEntry, false),
                Arguments.of("HashMap same size but different values", hashMapSameSizeDifferentValues, false)
        );
    }

    private static Stream<Arguments> exceptionEqualityProvider() {
        // Map whose entrySet() returns null
        Map<Integer, String> mapWithNullEntrySet = new AbstractMap<>() {
            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return null;
            }

            @Override
            public String put(Integer key, String value) {
                return null;
            }
        };

        // Map whose entrySet() throws UnsupportedOperationException
        Map<Integer, String> mapWithUnsupportedOperationEntrySet = new AbstractMap<>() {
            @Override
            public Set<Entry<Integer, String>> entrySet() {
                throw new UnsupportedOperationException("entrySet not supported");
            }

            @Override
            public String put(Integer key, String value) {
                return null;
            }
        };

        // Map whose entrySet() throws IllegalStateException
        Map<Integer, String> mapWithIllegalStateEntrySet = new AbstractMap<>() {
            @Override
            public Set<Entry<Integer, String>> entrySet() {
                throw new IllegalStateException("illegal state");
            }

            @Override
            public String put(Integer key, String value) {
                return null;
            }
        };

        // Map that throws ConcurrentModificationException during entrySet().equals(...)
        Map<Integer, String> concurrentModifyingMap = new AbstractMap<>() {
            private final Map<Integer, String> delegate = new HashMap<>() {{
                put(1, "A");
                put(2, "B");
                put(3, "C");
            }};

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return new AbstractSet<>() {
                    @Override
                    public Iterator<Entry<Integer, String>> iterator() {
                        Iterator<Entry<Integer, String>> it = delegate.entrySet().iterator();
                        return new Iterator<>() {
                            private boolean first = true;

                            @Override
                            public boolean hasNext() {
                                return it.hasNext();
                            }

                            @Override
                            public Entry<Integer, String> next() {
                                if (first) {
                                    first = false;
                                    // Simulate concurrent modification
                                    delegate.put(4, "D");
                                    throw new ConcurrentModificationException("simulated concurrent modification");
                                }
                                return it.next();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return delegate.size();
                    }
                };
            }

            @Override
            public String put(Integer key, String value) {
                return delegate.put(key, value);
            }
        };

        return Stream.of(
                Arguments.of("Map with null entrySet()", mapWithNullEntrySet, NullPointerException.class),
                Arguments.of("Map with entrySet throwing UnsupportedOperationException", mapWithUnsupportedOperationEntrySet, UnsupportedOperationException.class),
                Arguments.of("Map with entrySet throwing IllegalStateException", mapWithIllegalStateEntrySet, IllegalStateException.class),
                Arguments.of("Map that throws ConcurrentModificationException during equals", concurrentModifyingMap, ConcurrentModificationException.class)
        );
    }

    @Test
    void equalsSameInstance() {
        assertTrue(cache.equals(cache), "Cache should be equal to itself");
    }

    @Test
    void equalsNull() {
        assertFalse(cache.equals(null), "Cache should not be equal to null");
    }

    @Test
    void equalsDifferentType() {
        assertFalse(cache.equals("some string"), "Cache should not be equal to an object of a different type");
    }

    @Test
    void equalsMapWithSameEntries() {
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "A");
        other.put(2, "B");
        other.put(3, "C");
        assertTrue(cache.equals(other), "Cache should be equal to another Map with the same entries");
    }

    @Test
    void equalsMapWithDifferentEntries() {
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "A");
        other.put(2, "X"); // different value
        assertFalse(cache.equals(other), "Cache should not be equal to a Map with different entries");
    }

    @Test
    void equalsAnotherTTLCacheWithSameEntries() {
        TTLCache<Integer, String> otherCache = new TTLCache<>(10_000, -1);
        otherCache.put(1, "A");
        otherCache.put(2, "B");
        otherCache.put(3, "C");
        assertTrue(cache.equals(otherCache), "Two TTLCache instances with identical entries should be equal");
        otherCache.clear();
    }

    @Test
    void equalsAnotherTTLCacheWithDifferentEntries() {
        TTLCache<Integer, String> otherCache = new TTLCache<>(10_000, -1);
        otherCache.put(1, "A");
        otherCache.put(2, "B");
        otherCache.put(3, "Z");
        assertFalse(cache.equals(otherCache), "Two TTLCache instances with different entries should not be equal");
        otherCache.clear();
    }

    @Test
    void equalsAfterAllEntriesExpired() throws InterruptedException {
        // Use a short TTL so entries expire quickly
        TTLCache<Integer, String> shortLivedCache = new TTLCache<>(200, -1, 50);
        shortLivedCache.put(1, "A");
        shortLivedCache.put(2, "B");
        // Wait for expiration
        Thread.sleep(300);
        // Both caches should now be empty
        Map<Integer, String> emptyMap = new HashMap<>();
        assertTrue(shortLivedCache.equals(emptyMap), "Expired cache should be equal to an empty map");
        shortLivedCache.clear();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalEqualityProvider")
    void equalsAdditionalScenarios(String description, Map<Integer, String> other, boolean expected) {
        assertEquals(expected, cache.equals(other), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionEqualityProvider")
    void equalsExceptionScenarios(String description, Map<Integer, String> badMap, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> cache.equals(badMap), description);
    }
}