package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class CompactMap_getLogicalValueType_17_SBTest {

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Create a fresh CompactMap instance (any constructor works – we will overwrite its internal state)
        CompactMap map = new CompactMap();

        // ---- ARRAY case ----
        Object[] arrayVal = new Object[]{"one", "two"};
        setVal(map, arrayVal);
        assertEquals("LogicalValueType should be ARRAY when val is an Object[]",
                LogicalValueType.ARRAY, map.getLogicalValueType());

        // ---- MAP case ----
        Map<String, String> innerMap = new HashMap<>();
        innerMap.put("a", "b");
        setVal(map, innerMap);
        assertEquals("LogicalValueType should be MAP when val is a Map",
                LogicalValueType.MAP, map.getLogicalValueType());

        // ---- EMPTY case ----
        // EMPTY_MAP is a private static field; obtain it via reflection.
        Field emptyMapField = CompactMap.class.getDeclaredField("EMPTY_MAP");
        emptyMapField.setAccessible(true);
        Object emptyMap = emptyMapField.get(null);
        setVal(map, emptyMap);
        assertEquals("LogicalValueType should be EMPTY when val equals EMPTY_MAP",
                LogicalValueType.EMPTY, map.getLogicalValueType());

        // ---- ENTRY case ----
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.CompactMap$CompactMapEntry");
        Constructor<?> entryCtor = entryClass.getDeclaredConstructor(Object.class, Object.class);
        entryCtor.setAccessible(true);
        Object entryInstance = entryCtor.newInstance("key", "value");
        setVal(map, entryInstance);
        assertEquals("LogicalValueType should be ENTRY when val is a CompactMapEntry",
                LogicalValueType.ENTRY, map.getLogicalValueType());

        // ---- OBJECT case ----
        Object plainObject = new Object();
        setVal(map, plainObject);
        assertEquals("LogicalValueType should be OBJECT for any non‑array, non‑map, non‑entry value",
                LogicalValueType.OBJECT, map.getLogicalValueType());
    }

    /**
     * Helper that uses reflection to replace the private {@code val} field inside a CompactMap.
     */
    private static void setVal(CompactMap map, Object newVal) throws Exception {
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, newVal);
    }
}
