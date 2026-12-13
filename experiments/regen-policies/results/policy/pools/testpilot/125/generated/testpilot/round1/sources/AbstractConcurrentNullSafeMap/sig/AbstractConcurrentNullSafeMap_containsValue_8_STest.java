package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSafeConcurrentHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_containsValue_8_STest {

    @Test
    public void testContainsValue() {
        // Use the concrete implementation provided by the library.
        AbstractConcurrentNullSafeMap<String, String> map = new NullSafeConcurrentHashMap<>();

        // Populate the map with a few entries, including a null value.
        map.put("key1", "value1");
        map.put("key2", "value2");
        map.put("key3", null);

        // Positive checks – the values we inserted must be reported as present.
        assertTrue("Map should contain value \"value1\"", map.containsValue("value1"));
        assertTrue("Map should contain value \"value2\"", map.containsValue("value2"));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative checks – values that were never added must not be reported as present.
        assertFalse("Map should not contain value \"value3\"", map.containsValue("value3"));
        assertFalse("Map should not contain a non‑null value when only null is stored for a key", 
                    map.containsValue("someOtherValue"));
    }
}
