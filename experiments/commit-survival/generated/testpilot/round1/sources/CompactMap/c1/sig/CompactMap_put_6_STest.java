package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_STest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Inserting a new key should return null and increase the size
        Integer previous = map.put("one", 1);
        assertNull("First insertion of a key must return null", previous);
        assertEquals("Size should be 1 after first insertion", 1, map.size());
        assertEquals("Value associated with 'one' should be 1", Integer.valueOf(1), map.get("one"));

        // 2. Inserting another new key
        previous = map.put("two", 2);
        assertNull("Second insertion of a new key must return null", previous);
        assertEquals("Size should be 2 after second insertion", 2, map.size());
        assertEquals("Value associated with 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // 3. Updating an existing key should return the old value and keep the size unchanged
        previous = map.put("one", 10);
        assertEquals("Updating an existing key must return the previous value", Integer.valueOf(1), previous);
        assertEquals("Size must remain 2 after updating an existing key", 2, map.size());
        assertEquals("Value associated with 'one' should be updated to 10", Integer.valueOf(10), map.get("one"));

        // 4. Inserting a null key (CompactMap permits null keys like HashMap)
        previous = map.put(null, 99);
        assertNull("First insertion of a null key must return null", previous);
        assertEquals("Size should be 3 after inserting null key", 3, map.size());
        assertEquals("Value associated with null key should be 99", Integer.valueOf(99), map.get(null));

        // 5. Updating the null key
        previous = map.put(null, 100);
        assertEquals("Updating null key must return previous value", Integer.valueOf(99), previous);
        assertEquals("Size must stay 3 after updating null key", 3, map.size());
        assertEquals("Value associated with null key should be updated to 100", Integer.valueOf(100), map.get(null));
    }
}
