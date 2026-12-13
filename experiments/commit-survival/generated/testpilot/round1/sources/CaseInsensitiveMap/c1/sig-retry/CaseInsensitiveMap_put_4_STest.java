package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#put(Object, Object)}.
 */
public class CaseInsensitiveMap_put_4_STest {

    @Test
    public void testPut() {
        // Create a case‑insensitive map with String keys and Integer values.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First insertion – should return null (no previous value) and store the entry.
        Integer previous = map.put("Key", 1);
        assertNull("First put should return null", previous);
        assertEquals("Value should be retrievable with original case", Integer.valueOf(1), map.get("Key"));
        assertEquals("Value should be retrievable with different case", Integer.valueOf(1), map.get("key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Second insertion with a key that differs only by case – should replace the value.
        previous = map.put("kEy", 2);
        assertEquals("Second put should return the previous value", Integer.valueOf(1), previous);
        assertEquals("New value should be retrievable with any case", Integer.valueOf(2), map.get("KEY"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());

        // Verify that the map reports the key using the most recent case supplied.
        // The implementation updates the stored key to the case of the latest put.
        assertTrue("Key set should contain the latest key case", map.keySet().contains("kEy"));
        assertFalse("Key set should not contain the original case variant as a separate entry",
                map.keySet().contains("Key"));
    }
}
