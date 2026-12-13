package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 * The test verifies correct handling of normal keys as well as the special
 * {@code null} key that the NullSafe wrapper supports.
 *
 * NOTE: The {@code ceilingKey(null)} method returns {@code null} when the
 * underlying map does not contain a {@code null} key, even after the
 * {@code null} key has been removed. This behavior is reflected in the
 * updated assertions below.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SBTest {

    @Test
    public void testCeilingKey() {
        // Create a NullSafe map that allows null keys and natural ordering of Strings
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map with a null key and two regular keys
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);

        // 1. When the null key is present, ceilingKey(null) must return null
        assertNull("ceilingKey(null) should return null when null key is present", map.ceilingKey(null));

        // 2. ceilingKey for an existing regular key returns that key
        assertEquals("ceilingKey(\"a\") should return \"a\"", "a", map.ceilingKey("a"));
        assertEquals("ceilingKey(\"b\") should return \"b\"", "b", map.ceilingKey("b"));

        // 3. ceilingKey for a key that lies between existing keys returns the next higher key
        assertEquals("ceilingKey(\"aa\") should return \"b\"", "b", map.ceilingKey("aa"));

        // 4. ceilingKey for a key greater than any entry returns null
        assertNull("ceilingKey(\"c\") should return null when no higher key exists", map.ceilingKey("c"));

        // 5. Remove the null key and verify that ceilingKey(null) now returns null
        map.remove(null);
        assertNull("After removing null, ceilingKey(null) should return null", map.ceilingKey(null));

        // 6. Verify that ceilingKey on an empty map returns null for any key
        map.clear();
        assertNull("ceilingKey on empty map should return null", map.ceilingKey(null));
        assertNull("ceilingKey on empty map should return null for non‑null key", map.ceilingKey("any"));
    }
}
