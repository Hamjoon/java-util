package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsValue_9_STest {

    @Test
    public void testContainsValue() {
        // Create an LRUCache with a small max size so we can trigger eviction.
        // The LockingLRUCacheStrategy is the default thread‑safe strategy used by the library.
        LRUCache<Integer, String> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Basic positive/negative checks.
        assertTrue("Cache should contain value \"two\"", cache.containsValue("two"));
        assertFalse("Cache should not contain value \"four\"", cache.containsValue("four"));

        // Insert a fourth entry – this should evict the least‑recently‑used entry (key 1, value "one").
        cache.put(4, "four");

        // Verify that the evicted value is no longer reported.
        assertFalse("Evicted value \"one\" should no longer be present", cache.containsValue("one"));
        // The newly added value must be reported.
        assertTrue("Cache should now contain value \"four\"", cache.containsValue("four"));

        // Verify that a null value is handled correctly.
        cache.put(5, null);
        assertTrue("Cache should report presence of a null value", cache.containsValue(null));

        // Ensure that containsValue does not mistakenly return true for a different null‑like object.
        assertFalse("Cache should not report a non‑existent null‑like value", cache.containsValue("null"));
    }
}
