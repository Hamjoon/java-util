package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableMap_put_12_STest {

    @Test
    public void testPut() {
        // Create a SealableMap and verify normal put behavior
        SealableMap<String, Integer> map = new SealableMap<>();

        // First insertion should return null (no previous value)
        Integer previous = map.put("one", 1);
        assertNull("First put should return null", previous);
        assertEquals("Map should contain the inserted value", Integer.valueOf(1), map.get("one"));

        // Second insertion with same key should return the old value
        previous = map.put("one", 2);
        assertEquals("Second put should return the previous value", Integer.valueOf(1), previous);
        assertEquals("Map should contain the new value after replacement", Integer.valueOf(2), map.get("one"));

        // Seal the map and verify that further puts are prohibited
        map.seal(); // make the map immutable

        try {
            map.put("two", 2);
            fail("Expected IllegalStateException when putting into a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message contains a hint about sealing
            assertThat(e.getMessage(), containsString("sealed"));
        }

        // Ensure the map content has not changed after the failed put
        assertFalse("Map should not contain the new key after failed put", map.containsKey("two"));
        assertEquals("Existing entry should remain unchanged", Integer.valueOf(2), map.get("one"));
    }
}
