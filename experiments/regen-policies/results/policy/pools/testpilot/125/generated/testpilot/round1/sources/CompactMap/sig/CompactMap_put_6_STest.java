package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#put(Object, Object)}.
 */
public class CompactMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Inserting a new key should return null and increase the size
        Integer previous = map.put("one", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Size should be 1 after first insertion", 1, map.size());
        assertEquals("Value associated with 'one' should be 1", Integer.valueOf(1), map.get("one"));

        // 2. Inserting another new key
        previous = map.put("two", 2);
        assertNull("Second insertion of a new key should return null", previous);
        assertEquals("Size should be 2 after second insertion", 2, map.size());
        assertEquals("Value associated with 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // 3. Updating an existing key should return the old value and keep size unchanged
        previous = map.put("one", 10);
        assertEquals("Updating existing key should return previous value", Integer.valueOf(1), previous);
        assertEquals("Size should remain 2 after updating an existing key", 2, map.size());
        assertEquals("Value associated with 'one' should be updated to 10", Integer.valueOf(10), map.get("one"));

        // 4. Putting a null value is allowed (CompactMap permits null values)
        previous = map.put("two", null);
        assertEquals("Replacing with null should return previous non‑null value", Integer.valueOf(2), previous);
        assertEquals("Size should stay the same after putting null value", 2, map.size());
        assertNull("Value associated with 'two' should now be null", map.get("two"));

        // 5. Verify that the map still contains the correct keys
        assertTrue("Map should contain key 'one'", map.containsKey("one"));
        assertTrue("Map should contain key 'two'", map.containsKey("two"));
        assertFalse("Map should not contain a non‑existent key", map.containsKey("three"));
    }
}
