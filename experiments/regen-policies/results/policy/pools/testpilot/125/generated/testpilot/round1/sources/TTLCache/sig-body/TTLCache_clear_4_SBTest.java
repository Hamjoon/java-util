package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code clear()} method of {@link TTLCache}.
 * The test verifies that:
 * <ul>
 *   <li>All entries are removed (size becomes 0 and look‑ups return {@code null}).</li>
 *   <li>The internal doubly‑linked list used for LRU ordering is reset
 *       (head.next points to tail and tail.prev points to head).</li>
 *   <li>The cache can be used again after a clear.</li>
 * </ul>
 */
public class TTLCache_clear_4_SBTest {

    @Test
    public void testClear() throws Exception {
        // Create a cache with a generous TTL so entries do not expire during the test.
        TTLCache<String, String> cache = new TTLCache<>(10_000L);

        // Populate the cache with a few entries.
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Verify that the entries are present.
        assertEquals(3, cache.size());
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
        assertEquals("3", cache.get("three"));

        // Clear the cache.
        cache.clear();

        // After clear the cache must be empty.
        assertEquals(0, cache.size());
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));

        // Verify the internal linked‑list has been reset.
        // The cache has private fields named 'head' and 'tail' that are linked nodes.
        Field headField = TTLCache.class.getDeclaredField("head");
        Field tailField = TTLCache.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(cache);
        Object tail = tailField.get(cache);

        // Both head and tail are of the same (private) node type.
        // The node type has 'next' and 'prev' fields.
        Field nextField = head.getClass().getDeclaredField("next");
        Field prevField = tail.getClass().getDeclaredField("prev");
        nextField.setAccessible(true);
        prevField.setAccessible(true);
        Object headNext = nextField.get(head);
        Object tailPrev = prevField.get(tail);

        // After clear, head.next should be tail and tail.prev should be head.
        assertSame("head.next should point to tail after clear", tail, headNext);
        assertSame("tail.prev should point to head after clear", head, tailPrev);

        // The cache should be usable again – add a new entry and verify it works.
        cache.put("four", "4");
        assertEquals(1, cache.size());
        assertEquals("4", cache.get("four"));
    }
}
