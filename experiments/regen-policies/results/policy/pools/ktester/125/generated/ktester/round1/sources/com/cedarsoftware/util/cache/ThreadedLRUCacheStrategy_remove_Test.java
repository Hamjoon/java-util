package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_remove_Test {

    private ThreadedLRUCacheStrategy<String, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (any values > the minimum are fine)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination.
        cache.clear();
    }

    /**
     * The shared scheduler used by all ThreadedLRUCacheStrategy instances must be shut down
     * after all tests to avoid thread‑leak warnings.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<Arguments> provideExistingKey() {
        return Stream.of(Arguments.of("alpha", "value1"));
    }

    private static Stream<Arguments> provideNonExistingKey() {
        return Stream.of(Arguments.of("missing"));
    }

    @Test
    void remove_existingKey_returnsValueAndRemovesEntry() {
        // given
        cache.put("one", "1");
        cache.put("two", "2");
        assertEquals(2, cache.size());
        // when
        String removed = cache.remove("one");
        // then
        assertEquals("1", removed, "remove should return the value associated with the key");
        assertFalse(cache.containsKey("one"), "key should no longer be present after removal");
        assertEquals(1, cache.size(), "size should decrease by one after removal");
    }

    @Test
    void remove_nonExistingKey_returnsNull() {
        // given: put a different entry so the cache is not empty
        cache.put("someKey", "someValue");
        int sizeBefore = cache.size();
        // when
        // fixed: use a literal key
        String removed = cache.remove("missing");
        // then
        assertNull(removed, "remove should return null when the key is not present");
        assertEquals(sizeBefore, cache.size(), "size must stay unchanged when removing a missing key");
    }

    @Test
    void remove_nullKey_whenPresent_returnsValue() {
        // given
        cache.put(null, "nullValue");
        assertTrue(cache.containsKey(null));
        // when
        String removed = cache.remove(null);
        // then
        assertEquals("nullValue", removed, "remove should return the stored value for a null key");
        assertFalse(cache.containsKey(null), "null key should be removed");
        assertEquals(0, cache.size(), "cache should be empty after removal");
    }

    @Test
    void remove_nullKey_whenAbsent_returnsNull() {
        // given
        assertFalse(cache.containsKey(null));
        // when
        String removed = cache.remove(null);
        // then
        assertNull(removed, "remove should return null for a missing null key");
        assertEquals(0, cache.size(), "cache should remain empty");
    }

    @Test
    void remove_afterClear_returnsNullAndLeavesCacheEmpty() {
        // given
        cache.put("alpha", "value1");
        cache.put("beta", "value2");
        cache.clear();
        assertEquals(0, cache.size());
        // when
        String removed = cache.remove("alpha");
        // then
        assertNull(removed, "remove on an empty cache must return null");
        assertEquals(0, cache.size(), "cache should remain empty");
    }

    /**
     * removeExistingKey
     */
    @ParameterizedTest(name = "[{index}] remove key={0} expects value={1}")
    @MethodSource("provideExistingKey")
    void remove_existingKey_returnsValue(String key, String storedValue) {
        // given
        cache.put(key, storedValue);
        int sizeBefore = cache.size();
        // when
        String removed = cache.remove(key);
        // then
        assertEquals(storedValue, removed, "remove should return the value associated with the key");
        assertFalse(cache.containsKey(key), "key should no longer be present after removal");
        assertEquals(sizeBefore - 1, cache.size(), "size should decrease by one after removal");
    }

    /**
     * removeKeyWithNullValue
     */
    @Test
    void remove_keyWithNullValue_returnsNullButRemovesEntry() {
        // given
        cache.put("nullValueKey", null);
        assertTrue(cache.containsKey("nullValueKey"));
        int sizeBefore = cache.size();
        // when
        String removed = cache.remove("nullValueKey");
        // then
        assertNull(removed, "remove should return null when the stored value is null");
        assertFalse(cache.containsKey("nullValueKey"), "the entry must be removed");
        assertEquals(sizeBefore - 1, cache.size(), "size should decrease by one after removal");
    }

    /**
     * removeDifferentTypeKey
     */
    @Test
    void remove_differentTypeKey_returnsNullWithoutException() {
        // given
        cache.put("alpha", "value1");
        int sizeBefore = cache.size();
        // when
        // Integer key on a String‑keyed cache
        String removed = cache.remove(123);
        // then
        assertNull(removed, "remove should return null when key type does not match");
        assertEquals(sizeBefore, cache.size(), "size must stay unchanged when removing with a mismatched key type");
    }

    /**
     * removeMultipleEntries
     */
    @Test
    void remove_multipleEntries_removesOnlyTargetedKey() {
        // given
        cache.put("alpha", "value1");
        cache.put("beta", "value2");
        cache.put("gamma", "value3");
        int sizeBefore = cache.size();
        // when
        String removed = cache.remove("beta");
        // then
        assertEquals("value2", removed, "remove should return the value of the removed key");
        assertFalse(cache.containsKey("beta"), "removed key must no longer be present");
        assertTrue(cache.containsKey("alpha"), "other keys must stay");
        assertTrue(cache.containsKey("gamma"), "other keys must stay");
        assertEquals(sizeBefore - 1, cache.size(), "size should decrease by one after removal");
    }

    /**
     * remove with an incompatible key object – no exception expected
     */
    @Test
    void remove_incompatibleKeyObject_returnsNullWithoutException() {
        // given
        cache.put("alpha", "value1");
        // not a String and not comparable
        Object strangeKey = new Object();
        int sizeBefore = cache.size();
        // when / then
        assertDoesNotThrow(() -> {
            String removed = cache.remove(strangeKey);
            assertNull(removed, "remove should return null for a key that cannot match any entry");
        }, "remove must not throw ClassCastException for an arbitrary Object key");
        assertEquals(sizeBefore, cache.size(), "size must stay unchanged when removal does not find a match");
    }

    /**
     * remove null key on a cache that tolerates null – no exception expected
     */
    @Test
    void remove_nullKey_whenCacheAllowsNull_returnsNullOrValue() {
        // given
        // Do not put any entry for null – cache should simply return null
        int sizeBefore = cache.size();
        // when / then
        assertDoesNotThrow(() -> {
            String removed = cache.remove(null);
            assertNull(removed, "remove should return null when null key is absent");
        }, "remove must not throw NullPointerException for a null key");
        assertEquals(sizeBefore, cache.size(), "size must stay unchanged when null key is absent");
    }
}
