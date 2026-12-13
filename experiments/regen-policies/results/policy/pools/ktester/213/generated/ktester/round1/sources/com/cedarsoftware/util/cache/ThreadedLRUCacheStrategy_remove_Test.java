package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_remove_Test {

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Create a cache instance that will be reused for each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Small capacity and a reasonable cleanup delay – the purge task will not interfere with our simple tests.
        cache = new ThreadedLRUCacheStrategy<>(10, 50);
    }

    /**
     * Ensure the cache is cleared after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * Removing a key that exists should return the associated value and delete the entry.
     */
    @Test
    void removeExistingKeyReturnsValueAndDeletesEntry() {
        // given
        String key = "alpha";
        Integer value = 42;
        cache.put(key, value);
        assertEquals(1, cache.size(), "Cache should contain one entry after put.");
        // when
        Integer removed = cache.remove(key);
        // then
        assertEquals(value, removed, "remove should return the value associated with the key.");
        assertFalse(cache.containsKey(key), "Cache should no longer contain the removed key.");
        assertNull(cache.get(key), "get should return null for a removed key.");
        assertEquals(0, cache.size(), "Cache size should be zero after removal.");
    }

    /**
     * Removing a key that does not exist should return {@code null} and leave the cache unchanged.
     */
    @Test
    void removeNonExistingKeyReturnsNullAndLeavesCacheUntouched() {
        // given
        cache.put("first", 1);
        cache.put("second", 2);
        int originalSize = cache.size();
        // when
        Integer removed = cache.remove("missing");
        // then
        assertNull(removed, "remove should return null when the key is absent.");
        assertEquals(originalSize, cache.size(), "Cache size should remain unchanged.");
        assertTrue(cache.containsKey("first"));
        assertTrue(cache.containsKey("second"));
    }

    /**
     * Removing a {@code null} key should propagate {@link NullPointerException}.
     */
    @Test
    void removeNullKeyThrowsNPE() {
        // given
        cache.put("someKey", 123);
        // when / then
        assertThrows(NullPointerException.class, () -> cache.remove(null), "remove(null) should throw NullPointerException as defined by ConcurrentMap.");
    }

    /**
     * After {@code clear()}, removing any previously present key must return {@code null}.
     */
    @Test
    void removeAfterClearReturnsNull() {
        // given
        cache.put("gamma", 7);
        cache.clear();
        assertEquals(0, cache.size(), "Cache should be empty after clear.");
        // when
        Integer removed = cache.remove("gamma");
        // then
        assertNull(removed, "remove should return null because the entry was cleared.");
    }

    /**
     * Removing a key of a different type should not match and return {@code null}.
     */
    @Test
    void removeKeyOfDifferentTypeReturnsNull() {
        // Use a cache that accepts Object keys/values to store an Integer key.
        ThreadedLRUCacheStrategy<Object, Object> mixedCache = new ThreadedLRUCacheStrategy<>(10, 50);
        mixedCache.put(123, "intKey");
        assertTrue(mixedCache.containsKey(123));
        // Attempt to remove using a String with the same textual representation.
        Object removed = mixedCache.remove("123");
        assertNull(removed, "remove should return null when key types differ even if equals() would be true for their string forms.");
        assertTrue(mixedCache.containsKey(123), "Original entry should remain untouched.");
    }

    /**
     * Removing a key whose stored value is {@code null} should return {@code null} and delete the entry.
     */
    @Test
    void removeKeyWithNullValueReturnsNullAndDeletesEntry() {
        // given
        cache.put("delta", null);
        assertTrue(cache.containsKey("delta"));
        assertNull(cache.get("delta"));
        // when
        Integer removed = cache.remove("delta");
        // then
        assertNull(removed, "remove should return the stored null value.");
        assertFalse(cache.containsKey("delta"), "Key should be removed from the cache.");
        assertEquals(0, cache.size(), "Cache should be empty after removal.");
    }

    /**
     * Removing the same key twice: first returns the value, second returns {@code null}.
     */
    @Test
    void removeSameKeyTwice() {
        // given
        cache.put("epsilon", 55);
        assertEquals(1, cache.size());
        // first removal
        Integer first = cache.remove("epsilon");
        assertEquals(55, first, "First removal should return the stored value.");
        assertFalse(cache.containsKey("epsilon"));
        assertEquals(0, cache.size());
        // second removal
        Integer second = cache.remove("epsilon");
        assertNull(second, "Second removal should return null because the key no longer exists.");
    }

    /**
     * Keys that are equal but not the same instance should still match.
     */
    @Test
    void removeKeyWithEqualButDistinctObject() {
        // given
        String keyInCache = new String("zeta");
        cache.put(keyInCache, 77);
        assertTrue(cache.containsKey("zeta"));
        // when removing with a different String instance having the same contents
        Integer removed = cache.remove(new String("zeta"));
        // then
        assertEquals(77, removed, "remove should match keys via equals() even if they are distinct objects.");
        assertFalse(cache.containsKey("zeta"));
    }

    /**
     * Removing from an empty cache should simply return {@code null}.
     */
    @Test
    void removeFromEmptyCacheReturnsNull() {
        // precondition: cache is empty
        assertEquals(0, cache.size());
        // when
        Integer removed = cache.remove("theta");
        // then
        assertNull(removed, "remove on empty cache should return null.");
        assertEquals(0, cache.size(), "Cache should remain empty.");
    }

    /**
     * Simulate a corrupted internal state where the underlying map is {@code null}.
     */
    @Test
    void removeWithInternalCacheNullThrowsNPE() throws Exception {
        // Create a fresh instance; we will corrupt its private field via reflection.
        ThreadedLRUCacheStrategy<String, Integer> brokenCache = new ThreadedLRUCacheStrategy<>(10, 50);
        brokenCache.put("anyKey", 1);
        // Access the private 'cache' field and set it to null.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(brokenCache, null);
        // The remove call should now throw NullPointerException because cache is null.
        assertThrows(NullPointerException.class, () -> brokenCache.remove("anyKey"), "When internal cache map is null, remove should throw NullPointerException.");
    }
}
