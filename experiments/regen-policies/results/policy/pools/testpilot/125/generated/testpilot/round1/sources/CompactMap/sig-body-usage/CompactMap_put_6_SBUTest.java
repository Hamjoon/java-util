package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SBUTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. First insertion – should return null and store the value
        Integer previous = map.put("one", 1);
        assertNull("First put should return null", previous);
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Overwrite existing key – should return the old value
        previous = map.put("one", 2);
        assertEquals("Overwriting should return previous value 1", Integer.valueOf(1), previous);
        assertEquals("Value for key 'one' should be updated to 2", Integer.valueOf(2), map.get("one"));
        assertEquals("Map size should remain 1 after overwrite", 1, map.size());

        // 3. Insert a second distinct key – still returns null
        previous = map.put("two", 3);
        assertNull("Putting a new key should return null", previous);
        assertEquals("Value for key 'two' should be 3", Integer.valueOf(3), map.get("two"));
        assertEquals("Map size should be 2 after second distinct insertion", 2, map.size());

        // 4. Insert a third key – forces transition to the backing map implementation
        previous = map.put("three", 4);
        assertNull("Putting a third new key should return null", previous);
        assertEquals("Value for key 'three' should be 4", Integer.valueOf(4), map.get("three"));
        assertEquals("Map size should be 3 after third insertion", 3, map.size());

        // 5. Verify that all keys are still accessible and correct
        assertEquals("Key 'one' should still map to 2", Integer.valueOf(2), map.get("one"));
        assertEquals("Key 'two' should still map to 3", Integer.valueOf(3), map.get("two"));
        assertEquals("Key 'three' should still map to 4", Integer.valueOf(4), map.get("three"));
    }
}
