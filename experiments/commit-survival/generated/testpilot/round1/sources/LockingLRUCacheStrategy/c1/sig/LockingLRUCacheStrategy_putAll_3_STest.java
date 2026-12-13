package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a small capacity so we can verify eviction behaviour.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // --------------------------------------------------------------------
        // 1) Simple putAll – map size smaller than capacity, all entries appear.
        // --------------------------------------------------------------------
        Map<String, Integer> firstMap = new ConcurrentHashMapNullSafe<>();
        firstMap.put("a", 1);
        firstMap.put("b", 2);
        firstMap.put("c", 3);

        cache.putAll(firstMap);

        assertThat("Cache size after first putAll", cache.size(), is(3));
        assertThat(cache.get("a"), is(1));
        assertThat(cache.get("b"), is(2));
        assertThat(cache.get("c"), is(3));

        // --------------------------------------------------------------------
        // 2) putAll with overlapping keys – values are replaced, size unchanged.
        // --------------------------------------------------------------------
        Map<String, Integer> overlapMap = new ConcurrentHashMapNullSafe<>();
        overlapMap.put("b", 20);   // existing key, new value
        overlapMap.put("d", 4);    // new key

        cache.putAll(overlapMap);

        // size should now be 4, but capacity is 3 → one entry must be evicted.
        // The LRU entry after the previous operations is "a" (never accessed again).
        assertThat("Cache size after second putAll (capacity 3)", cache.size(), is(3));
        assertThat("Key 'b' should have updated value", cache.get("b"), is(20));
        assertThat("Key 'c' should still be present", cache.get("c"), is(3));
        assertThat("Key 'd' should be present", cache.get("d"), is(4));
        assertThat("Key 'a' should have been evicted", cache.get("a"), nullValue());

        // --------------------------------------------------------------------
        // 3) putAll with a map larger than capacity – only the most recent
        //    entries (according to LRU policy) survive.
        // --------------------------------------------------------------------
        Map<String, Integer> largeMap = new ConcurrentHashMapNullSafe<>();
        largeMap.put("e", 5);
        largeMap.put("f", 6);
        largeMap.put("g", 7);
        largeMap.put("h", 8); // 4 entries, capacity is still 3

        cache.putAll(largeMap);

        // After inserting 4 new entries, the cache must contain exactly 3 of them.
        // The LRU policy will have evicted the least‑recently used among the
        // previously present keys ("c", "d", "b") before accommodating the new ones.
        // The exact set depends on internal ordering, but we can assert that
        // the cache size is 3 and that at least three of the newly added keys are present.
        assertThat("Cache size after third putAll", cache.size(), is(3));
        int presentNewKeys = 0;
        if (cache.get("e") != null) presentNewKeys++;
        if (cache.get("f") != null) presentNewKeys++;
        if (cache.get("g") != null) presentNewKeys++;
        if (cache.get("h") != null) presentNewKeys++;
        assertThat("At least three of the newly added keys should be present", presentNewKeys, greaterThanOrEqualTo(3));
    }
}
