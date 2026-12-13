package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SBDTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Put a new key – should return null and store the value
        Integer previous = map.put("a", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Value for key 'a' should be 1", Integer.valueOf(1), map.get("a"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Overwrite the same key – should return the old value and update the entry
        previous = map.put("a", 2);
        assertEquals("Overwriting should return the previous value", Integer.valueOf(1), previous);
        assertEquals("Value for key 'a' should be updated to 2", Integer.valueOf(2), map.get("a"));
        assertEquals("Map size should remain 1 after overwrite", 1, map.size());

        // 3. Add many more entries to force the internal representation to switch
        //    (CompactMap switches from compact array to a backing Map after a threshold)
        for (int i = 0; i < 20; i++) {
            String key = "k" + i;
            Integer value = i;
            previous = map.put(key, value);
            assertNull("Insertion of a new key should return null", previous);
            assertEquals("Stored value should match inserted value", value, map.get(key));
        }
        // 1 original entry + 20 new entries = 21 total
        assertEquals("Map size should reflect all inserted entries", 21, map.size());

        // 4. Verify that a null key is accepted (CompactMap permits null keys)
        previous = map.put(null, 5);
        assertNull("Inserting a null key for the first time should return null", previous);
        assertEquals("Value for null key should be 5", Integer.valueOf(5), map.get(null));
        assertEquals("Map size should now be 22 after adding null key", 22, map.size());

        // 5. Overwrite the null key – should return the previous value
        previous = map.put(null, 10);
        assertEquals("Overwriting null key should return previous value", Integer.valueOf(5), previous);
        assertEquals("Value for null key should be updated to 10", Integer.valueOf(10), map.get(null));
        assertEquals("Map size should remain 22 after overwriting null key", 22, map.size());
    }
}
