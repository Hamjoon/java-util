package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_get_Test {

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Creates a fresh cache instance before each test. The capacity and cleanup delay
     * are chosen arbitrarily but must satisfy the constructor's validation rules.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (both satisfy constructor constraints)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * Shuts down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
     * This prevents thread leakage when the test suite finishes.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Helper that reads the {@code timestamp} field of a {@code Node} via reflection.
     */
    private long getNodeTimestamp(Object node) throws Exception {
        // private static inner class
        Class<?> nodeClass = node.getClass();
        Field tsField = nodeClass.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        return (long) tsField.get(node);
    }

    private static Stream<Arguments> existenceProvider() {
        return Stream.of(Arguments.of("alpha", 42, true, "Existing non‑null value"), Arguments.of("missing", null, false, "Missing key"));
    }

    /**
     * Verifies that {@code get(Object)} returns the value that was previously {@code put}
     * into the cache and that a subsequent call still returns the same value.
     */
    @Test
    void get_ReturnsValueWhenKeyExists() {
        // given
        String key = "alpha";
        Integer value = 42;
        cache.put(key, value);
        // when
        Integer firstRead = cache.get(key);
        Integer secondRead = cache.get(key);
        // then
        assertNotNull(firstRead, "First read should not be null for an existing key");
        assertEquals(value, firstRead, "Returned value should match the one put into the cache");
        assertEquals(value, secondRead, "Subsequent reads should return the same value");
    }

    /**
     * Verifies that {@code get(Object)} returns {@code null} when the requested key is not
     * present in the cache.
     */
    @Test
    void get_ReturnsNullWhenKeyMissing() {
        // given
        String missingKey = "nonexistent";
        // when
        Integer result = cache.get(missingKey);
        // then
        assertNull(result, "get() should return null for a key that is not cached");
    }

    /**
     * Helper that retrieves the {@code Node} instance for a given key via reflection.
     */
    @SuppressWarnings("unchecked")
    private Object getNode(Object key) throws Exception {
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        ConcurrentMap<?, ?> internalMap = (ConcurrentMap<?, ?>) cacheField.get(cache);
        return internalMap.get(key);
    }

    /**
     * Group: key exists with non‑null value.
     * Checks both returned value and that the timestamp is refreshed.
     */
    @Test
    void get_ExistingKey_NonNullValue_UpdatesTimestamp() throws Exception {
        // given
        String key = "alpha";
        Integer value = 42;
        cache.put(key, value);
        Object nodeBefore = getNode(key);
        long tsBefore = getNodeTimestamp(nodeBefore);
        // when
        Integer result = cache.get(key);
        // then
        assertEquals(value, result, "Returned value must match the stored value");
        Object nodeAfter = getNode(key);
        long tsAfter = getNodeTimestamp(nodeAfter);
        assertTrue(tsAfter > tsBefore, "Timestamp must be newer after get()");
    }

    /**
     * Group: key exists with null value.
     * The cache should store a node whose value is {@code null} and still refresh its timestamp.
     */
    @Test
    void get_ExistingKey_NullValue_UpdatesTimestamp() throws Exception {
        // given
        String key = "nullValue";
        cache.put(key, null);
        Object nodeBefore = getNode(key);
        long tsBefore = getNodeTimestamp(nodeBefore);
        // when
        Integer result = cache.get(key);
        // then
        assertNull(result, "Value stored as null must be returned as null");
        Object nodeAfter = getNode(key);
        long tsAfter = getNodeTimestamp(nodeAfter);
        assertTrue(tsAfter > tsBefore, "Timestamp must be refreshed even when value is null");
    }

    /**
     * Group: null key present.
     * The cache accepts {@code null} as a key.
     */
    @Test
    void get_NullKey_ReturnsAssociatedValueAndUpdatesTimestamp() throws Exception {
        // given
        // using Integer to match the cache's value type
        Integer value = 999;
        cache.put(null, value);
        Object nodeBefore = getNode(null);
        long tsBefore = getNodeTimestamp(nodeBefore);
        // when
        Integer result = cache.get(null);
        // then
        assertEquals(value, result, "Value associated with null key must be returned");
        Object nodeAfter = getNode(null);
        long tsAfter = getNodeTimestamp(nodeAfter);
        assertTrue(tsAfter > tsBefore, "Timestamp must be refreshed for null key");
    }

    /**
     * Group: key with equal but different instance.
     */
    @Test
    void get_EqualButDifferentInstanceKey_RefreshesTimestamp() throws Exception {
        // given
        String literalKey = "beta";
        // different instance but equal
        String equalKey = new String("beta");
        cache.put(literalKey, 84);
        Object nodeBefore = getNode(literalKey);
        long tsBefore = getNodeTimestamp(nodeBefore);
        // when
        Integer result = cache.get(equalKey);
        // then
        assertEquals(84, result);
        Object nodeAfter = getNode(literalKey);
        long tsAfter = getNodeTimestamp(nodeAfter);
        assertTrue(tsAfter > tsBefore, "Timestamp must be updated for equal but distinct key instance");
    }

    /**
     * Group: key of incompatible type.
     */
    @Test
    void get_IncompatibleKeyType_ReturnsNull() {
        // given
        cache.put("someString", 123);
        // Integer, while cache expects String
        Integer incompatibleKey = 12345;
        // when
        Integer result = cache.get(incompatibleKey);
        // then
        assertNull(result, "Getting with an incompatible key type must return null");
    }

    /**
     * Group: after clear.
     */
    @Test
    void get_AfterClear_ReturnsNull() {
        // given
        cache.put("gamma", 7);
        cache.clear();
        // when
        Integer result = cache.get("gamma");
        // then
        assertNull(result, "After clear, previously stored key must no longer be present");
    }

    /**
     * Group: successive calls update timestamp each time.
     */
    @Test
    void get_SuccessiveCalls_IncrementTimestampMonotonically() throws Exception {
        // given
        String key = "delta";
        cache.put(key, 21);
        Object node = getNode(key);
        long ts1 = getNodeTimestamp(node);
        // first get
        Integer v1 = cache.get(key);
        long ts2 = getNodeTimestamp(getNode(key));
        assertEquals(21, v1);
        assertTrue(ts2 > ts1, "Timestamp after first get must be greater than initial timestamp");
        // second get
        Integer v2 = cache.get(key);
        long ts3 = getNodeTimestamp(getNode(key));
        assertEquals(21, v2);
        assertTrue(ts3 > ts2, "Timestamp after second get must be greater than after first get");
        // third get
        Integer v3 = cache.get(key);
        long ts4 = getNodeTimestamp(getNode(key));
        assertEquals(21, v3);
        assertTrue(ts4 > ts3, "Timestamp after third get must be greater than after second get");
    }

    /**
     * Group: value is mutable object reference.
     */
    @Test
    void get_ValueIsMutableObject_ReturnsSameInstance() {
        // given
        List<String> mutable = new ArrayList<>(Arrays.asList("a", "b"));
        ThreadedLRUCacheStrategy<String, List<String>> mutableCache = new ThreadedLRUCacheStrategy<>(5, 50);
        mutableCache.put("mutable", mutable);
        // when
        List<String> retrieved = mutableCache.get("mutable");
        // then
        assertSame(mutable, retrieved, "The retrieved mutable object must be the exact same instance");
    }

    /**
     * Group: NullPointerException when internal cache is null.
     */
    @Test
    void get_InternalCacheIsNull_ThrowsNullPointerException() throws Exception {
        // given: break the internal cache via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // when / then
        assertThrows(NullPointerException.class, () -> cache.get("anyKey"), "Calling get() when internal cache is null must throw NullPointerException");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("existenceProvider")
    void get_ParameterizedExistence(String key, Integer expected, boolean shouldExist, String description) {
        if (shouldExist) {
            cache.put(key, expected);
        }
        Integer result = cache.get(key);
        assertEquals(expected, result, description);
    }
}
