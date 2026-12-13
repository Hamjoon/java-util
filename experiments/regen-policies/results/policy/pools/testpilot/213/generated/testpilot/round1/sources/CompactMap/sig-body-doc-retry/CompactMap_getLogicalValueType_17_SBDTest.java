package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#getLogicalValueType()} covering all logical storage states.
 */
public class CompactMap_getLogicalValueType_17_SBDTest {

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Create a CompactMap instance – the internal storage field is named "val".
        CompactMap<Object, Object> map = new CompactMap<>();

        // Access the private field that holds the logical value.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. EMPTY state – the map is freshly created and should report EMPTY.
        // -----------------------------------------------------------------
        // No need to modify the field; the constructor already sets it to EMPTY_MAP.
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());

        // -----------------------------------------------------------------
        // 2. OBJECT state – a single raw object (not a CompactMapEntry) is stored.
        // -----------------------------------------------------------------
        Object singleObject = "just a value";
        valField.set(map, singleObject);
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());

        // -----------------------------------------------------------------
        // 3. ENTRY state – a single CompactMapEntry is stored.
        // -----------------------------------------------------------------
        // The easiest way to obtain a CompactMapEntry is to put a single entry
        // into the map; CompactMap stores that as a CompactMapEntry internally.
        map.clear();                     // reset any previous state
        map.put("key", "value");          // size == 1 → ENTRY state
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueType());

        // -----------------------------------------------------------------
        // 4. MAP state – a backing java.util.Map is stored (size > compactSize).
        // -----------------------------------------------------------------
        Map<Object, Object> backingMap = new HashMap<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        // Directly inject the map to force MAP state.
        valField.set(map, backingMap);
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueType());

        // -----------------------------------------------------------------
        // 5. ARRAY state – an Object[] is stored (compact array storage).
        // -----------------------------------------------------------------
        Object[] arrayStorage = new Object[] { "k1", "v1", "k2", "v2" };
        valField.set(map, arrayStorage);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());
    }
}
