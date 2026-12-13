package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // <-- corrected concrete implementation
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_containsKey_7_STest {

    @Test
    public void testContainsKey() {
        // Use a concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

        // Initially the map is empty – containsKey should be false for any key, including null.
        assertFalse("Empty map must not contain any key", map.containsKey("any"));
        assertFalse("Empty map must not contain null key", map.containsKey(null));

        // Put a key/value pair.
        map.put("one", 1);
        map.put("two", 2);

        // Positive look‑ups.
        assertTrue("Map should contain key \"one\"", map.containsKey("one"));
        assertTrue("Map should contain key \"two\"", map.containsKey("two"));

        // Different object but equal to an existing key.
        String anotherOne = new String("one");
        assertTrue("Map should contain an equal key instance", map.containsKey(anotherOne));

        // Negative look‑ups.
        assertFalse("Map should not contain unknown key", map.containsKey("three"));
        assertFalse("Map should not contain null key", map.containsKey(null));

        // Remove a key and verify the change.
        map.remove("one");
        assertFalse("After removal, map must not contain key \"one\"", map.containsKey("one"));
        assertTrue("Key \"two\" should still be present", map.containsKey("two"));
    }
}
