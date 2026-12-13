package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getLogicalValueType_17_STest {

    @Test
    public void testGetLogicalValueType() {
        // Create an empty CompactMap and verify its logical value type is EMPTY
        CompactMap<String, Object> map = new CompactMap<>();
        assertEquals("Empty map should report EMPTY logical value type",
                LogicalValueType.EMPTY, map.getLogicalValueType());

        // Add a non‑primitive (String) value – the logical type should become OBJECT
        map.put("key1", "a string value");
        assertEquals("Map containing a String should report OBJECT logical value type",
                LogicalValueType.OBJECT, map.getLogicalValueType());

        // Clear the map and add a primitive wrapper (Integer) – the logical type should become PRIMITIVE_WRAPPER
        map.clear();
        map.put("key2", Integer.valueOf(123));
        assertEquals("Map containing an Integer should report PRIMITIVE_WRAPPER logical value type",
                LogicalValueType.PRIMITIVE_WRAPPER, map.getLogicalValueType());
    }
}
