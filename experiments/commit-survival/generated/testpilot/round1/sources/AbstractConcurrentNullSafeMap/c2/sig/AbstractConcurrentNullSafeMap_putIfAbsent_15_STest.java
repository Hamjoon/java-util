package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_putIfAbsent_15_STest {

    @Test
    public void testPutIfAbsent() {
        // Use a concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1. Key not present – should insert and return null.
        Integer result1 = map.putIfAbsent("first", 10);
        assertNull("putIfAbsent should return null when the key is absent", result1);
        assertEquals("Value should be stored after putIfAbsent", Integer.valueOf(10), map.get("first"));

        // 2. Same key present – should NOT replace and return the existing value.
        Integer result2 = map.putIfAbsent("first", 20);
        assertEquals("putIfAbsent should return the existing value when key is present", Integer.valueOf(10), result2);
        assertEquals("Value must remain unchanged after a failed putIfAbsent", Integer.valueOf(10), map.get("first"));

        // 3. Null value handling – first insertion with null value.
        Integer result3 = map.putIfAbsent("nullValue", null);
        assertNull("putIfAbsent should return null when inserting a null value for a new key", result3);
        assertTrue("Map must contain the key with a null value", map.containsKey("nullValue"));
        assertNull("Stored value must be null", map.get("nullValue"));

        // 4. Attempt to replace a null value – should not replace and return the existing null.
        Integer result4 = map.putIfAbsent("nullValue", 30);
        assertNull("putIfAbsent should return the existing null value when key already maps to null", result4);
        assertNull("Value must remain null after a failed putIfAbsent on a null-mapped key", map.get("nullValue"));
    }
}
