package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_toString_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a relatively long TTL so that entries do not disappear during the
        // normal toString tests (except the explicit expiration test).
        ttlCache = new TTLCache<>(10_000, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that a stray background purge task does
        // not interfere with the next test.
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background executor used by TTLCache.
        TTLCache.shutdown();
    }

    @Test
    void testToStringEmptyCache() {
        // An empty cache should render as "{}"
        assertEquals("{}", ttlCache.toString(), "toString() of an empty cache must be exactly {}");
    }

    @Test
    void testToStringSingleEntry() {
        ttlCache.put(1, "A");
        // With a single entry the format must be "{key=value}"
        assertEquals("{1=A}", ttlCache.toString(), "toString() with a single entry should not contain commas");
    }

    @Test
    void testToStringMultipleEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        String result = ttlCache.toString();
        // The string must start with '{' and end with '}'
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result must be wrapped in braces");
        // Remove the surrounding braces and split on ", "
        String inner = result.substring(1, result.length() - 1);
        String[] parts = inner.split(", ");
        // We expect exactly three parts
        assertEquals(3, parts.length, "There should be three key=value pairs");
        // Verify that each expected pair appears (order is not guaranteed)
        Set<String> expected = new HashSet<>();
        expected.add("1=A");
        expected.add("2=B");
        expected.add("3=C");
        Set<String> actual = new HashSet<>();
        for (String p : parts) {
            actual.add(p);
        }
        assertEquals(expected, actual, "All key=value pairs must be present in the toString output");
    }

    @Test
    void testToStringAfterExpiration() throws InterruptedException {
        // Use a short TTL and a short cleanup interval so that entries expire quickly.
        ttlCache = new TTLCache<>(200, -1, 50);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        // Verify that entries are present before expiration.
        assertEquals("{1=A, 2=B}", ttlCache.toString(), "Cache should contain the two entries before they expire");
        // Wait longer than the TTL to let the background purge run.
        TimeUnit.MILLISECONDS.sleep(300);
        // After expiration the cache must be empty.
        assertEquals("{}", ttlCache.toString(), "toString() must show an empty cache after entries have expired");
    }

    /**
     * Test case derived from the JSON group "Null entrySet".
     * <p>
     * We create a subclass of {@link TTLCache} that deliberately returns {@code null}
     * from {@code entrySet()}. The {@code toString()} implementation then calls
     * {@code entrySet().iterator()}, which should throw a {@link NullPointerException}.
     * </p>
     */
    @Test
    @DisplayName("Null entrySet → NullPointerException")
    void testToStringWhenEntrySetIsNull() {
        // Create a cache that overrides entrySet() to return null.
        TTLCache<Integer, String> brokenCache = new TTLCache<Integer, String>(10_000, -1) {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                // force NPE in toString()
                return null;
            }
        };
        // The contract of toString() does not guard against a null entrySet,
        // so we expect a NullPointerException.
        assertThrows(NullPointerException.class, brokenCache::toString, "toString() should throw NullPointerException when entrySet() returns null");
    }
}
