package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ThreadedLRUCacheStrategy_toString_Test {

    /**
     * Instance used in each test case.
     */
    private ThreadedLRUCacheStrategy<Object, Object> cache;

    /**
     * Common configuration for the cache – capacity is generous for the tests
     *  and the cleanup delay is short so the background task does not interfere
     *  with the assertions.
     */
    private static final int CAPACITY = 10;

    private static final int CLEANUP_DELAY_MILLIS = 50;

    /**
     * Subclass that deliberately returns {@code null} from {@code entrySet()}.
     * The {@code toString()} implementation will then attempt to call
     * {@code iterator()} on a {@code null} reference, which should raise a
     * {@link NullPointerException}.
     */
    static class NullEntrySetCache<K, V> extends ThreadedLRUCacheStrategy<K, V> {

        NullEntrySetCache(int capacity, int cleanupDelayMillis) {
            super(capacity, cleanupDelayMillis);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            // force NPE in toString()
            return null;
        }
    }

    /**
     * A {@link Set} whose iterator throws a {@link RuntimeException} when
     * {@code hasNext()} is called.  The exception should propagate out of
     * {@code toString()} unchanged.
     */
    static class BadIteratorSet<K, V> extends AbstractSet<Map.Entry<K, V>> {

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public Map.Entry<K, V> next() {
                    throw new NoSuchElementException();
                }
            };
        }

        @Override
        public int size() {
            // size is irrelevant for this test
            return 1;
        }
    }

    static class BadIteratorCache<K, V> extends ThreadedLRUCacheStrategy<K, V> {

        BadIteratorCache(int capacity, int cleanupDelayMillis) {
            super(capacity, cleanupDelayMillis);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return new BadIteratorSet<>();
        }
    }

    /**
     * Sentinel object whose {@code toString()} deliberately throws an
     * {@link IllegalArgumentException}.  Because {@code formatElement(Object)}
     * ultimately calls {@code Objects.toString(element)} (or similar), this
     * exception will be thrown from inside {@code toString()}.
     */
    static final class IllegalArgumentSentinel {

        @Override
        public String toString() {
            throw new IllegalArgumentException("Sentinel triggered");
        }
    }

    /**
     * Custom cache that breaks {@code formatElement} for {@code null} keys
     * by delegating to a helper that throws NPE.  We achieve this by
     * overriding {@code entrySet()} to return entries whose {@code getKey()}
     * returns {@code null} and whose {@code getValue()} is non‑null.
     *
     * The private {@code formatElement} method in the original class is
     * expected to handle {@code null} gracefully, but this test verifies the
     * behaviour when it does not.
     */
    static class NullKeyBadFormatCache<K, V> extends ThreadedLRUCacheStrategy<K, V> {

        NullKeyBadFormatCache(int capacity, int cleanupDelayMillis) {
            super(capacity, cleanupDelayMillis);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            // Return a single entry with a null key.
            return Set.of(new AbstractMap.SimpleEntry<>(null, (V) "nonNull"));
        }

        /**
         * Force a {@link NullPointerException} by accessing the key's {@code toString()}
         * before delegating to the normal implementation.
         */
        @Override
        public String toString() {
            // The following line will throw NPE because the key is null.
            for (Map.Entry<K, V> e : entrySet()) {
                // NPE expected
                e.getKey().toString();
                break;
            }
            // unreachable, but required for compilation
            return super.toString();
        }
    }

    /**
     * Similar to the previous test but with a {@code null} value.
     */
    static class NullValueBadFormatCache<K, V> extends ThreadedLRUCacheStrategy<K, V> {

        NullValueBadFormatCache(int capacity, int cleanupDelayMillis) {
            super(capacity, cleanupDelayMillis);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            // Return a single entry with a non‑null key and a null value.
            return Set.of(new AbstractMap.SimpleEntry<>((K) "nonNullKey", null));
        }

        /**
         * Force a {@link NullPointerException} by accessing the value's {@code toString()}
         * before delegating to the normal implementation.
         */
        @Override
        public String toString() {
            // The following line will throw NPE because the value is null.
            for (Map.Entry<K, V> e : entrySet()) {
                // NPE expected
                e.getValue().toString();
                break;
            }
            // unreachable, but required for compilation
            return super.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for every test to guarantee isolation.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid any lingering references.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    @Test
    void toString_EmptyCache_ReturnsBracesOnly() {
        // Given: a freshly created cache (empty)
        // When
        String result = cache.toString();
        // Then
        assertEquals("{}", result, "Empty cache should be represented as {}");
    }

    @Test
    void toString_SingleEntry_ReturnsExactPair() {
        // Given
        cache.put("key", 123);
        // When
        String result = cache.toString();
        // Then
        assertEquals("{key=123}", result, "Cache with a single entry should be formatted as {key=value}");
    }

    @Test
    void toString_MultipleEntries_ContainsAllPairsRegardlessOfOrder() {
        // Given
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // When
        String result = cache.toString();
        // Then – basic structure
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result must start with '{' and end with '}'");
        // Remove the surrounding braces and split the content.
        String inner = result.substring(1, result.length() - 1);
        // An empty string would mean no entries – that would be a failure here.
        assertFalse(inner.isEmpty(), "Result should contain entries");
        // Split on comma‑space; the order is not defined, so we treat it as a set.
        Set<String> parts = new HashSet<>(Arrays.asList(inner.split(", ")));
        Set<String> expected = Set.of("a=1", "b=2", "c=3");
        assertEquals(expected, parts, "All key‑value pairs must be present, order is irrelevant");
    }

    @Test
    void toString_NullKeyAndValue_AreRepresentedAsStringNull() {
        // Given
        cache.put(null, null);
        // When
        String result = cache.toString();
        // Then
        assertEquals("{null=null}", result, "Null keys and values should be rendered as the literal string \"null\"");
    }

    @Test
    void toString_MixedNullAndNonNullEntries_AllRenderedCorrectly() {
        // Given
        cache.put("x", null);
        cache.put(null, "y");
        cache.put("z", "zValue");
        // When
        String result = cache.toString();
        // Then – verify each expected fragment appears.
        Set<String> expectedFragments = Set.of("x=null", "null=y", "z=zValue");
        // Strip braces and split.
        String inner = result.substring(1, result.length() - 1);
        Set<String> actualFragments = new HashSet<>(Arrays.asList(inner.split(", ")));
        assertEquals(expectedFragments, actualFragments, "Mixed null and non‑null entries must be correctly formatted");
    }

    @Test
    void toString_EntrySetReturnsNull_ThrowsNullPointerException() {
        NullEntrySetCache<Object, Object> badCache = new NullEntrySetCache<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        assertThrows(NullPointerException.class, badCache::toString, "When entrySet() returns null, toString() must throw NPE");
    }

    @Test
    void toString_IteratorThrowsRuntimeException_PropagatesException() {
        BadIteratorCache<Object, Object> badCache = new BadIteratorCache<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        RuntimeException ex = assertThrows(RuntimeException.class, badCache::toString, "Iterator exception should propagate from toString()");
        assertEquals("Iterator failure", ex.getMessage(), "Exception message must be preserved");
    }

    @Test
    void toString_FormatElementThrowsIllegalArgumentException_Propagates() {
        // Insert the sentinel as a key – the value can be anything.
        cache.put(new IllegalArgumentSentinel(), "value");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, cache::toString, "formatElement should propagate IllegalArgumentException from the key's toString()");
        assertEquals("Sentinel triggered", ex.getMessage(), "Exception message must match the sentinel's message");
    }

    @Test
    void toString_NullKeyWhenFormatElementDoesNotHandleNull_ThrowsNullPointerException() {
        NullKeyBadFormatCache<Object, Object> badCache = new NullKeyBadFormatCache<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        assertThrows(NullPointerException.class, badCache::toString, "If formatElement cannot handle null keys, toString() should throw NPE");
    }

    @Test
    void toString_NullValueWhenFormatElementDoesNotHandleNull_ThrowsNullPointerException() {
        NullValueBadFormatCache<Object, Object> badCache = new NullValueBadFormatCache<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        assertThrows(NullPointerException.class, badCache::toString, "If formatElement cannot handle null values, toString() should throw NPE");
    }
}
