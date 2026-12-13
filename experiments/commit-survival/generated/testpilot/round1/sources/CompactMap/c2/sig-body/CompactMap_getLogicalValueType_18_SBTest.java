package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.junit.Assert.*;

public class CompactMap_getLogicalValueType_18_SBTest {

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Create a CompactMap instance (any generic types are fine)
        CompactMap<Object, Object> map = new CompactMap<>();

        // Access the private 'val' field that stores the logical representation
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);

        // Access the protected getLogicalValueType() method
        Method getLogicalValueType = CompactMap.class.getDeclaredMethod("getLogicalValueType");
        getLogicalValueType.setAccessible(true);

        // ---------- ARRAY ----------
        Object[] arrayVal = new Object[] { "one", "two" };
        valField.set(map, arrayVal);
        assertEquals(CompactMap.LogicalValueType.ARRAY,
                getLogicalValueType.invoke(map));

        // ---------- MAP ----------
        HashMap<Object, Object> innerMap = new HashMap<>();
        innerMap.put("a", 1);
        valField.set(map, innerMap);
        assertEquals(CompactMap.LogicalValueType.MAP,
                getLogicalValueType.invoke(map));

        // ---------- EMPTY ----------
        // The EMPTY_MAP constant is private; retrieve it via reflection
        Field emptyMapField = CompactMap.class.getDeclaredField("EMPTY_MAP");
        emptyMapField.setAccessible(true);
        Object emptyMapConst = emptyMapField.get(null);
        valField.set(map, emptyMapConst);
        assertEquals(CompactMap.LogicalValueType.EMPTY,
                getLogicalValueType.invoke(map));

        // ---------- ENTRY ----------
        // CompactMapEntry is a private static inner class; instantiate it reflectively
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.CompactMap$CompactMapEntry");
        Constructor<?> entryCtor = entryClass.getDeclaredConstructor(Object.class, Object.class);
        entryCtor.setAccessible(true);
        Object entryInstance = entryCtor.newInstance("key", "value");
        valField.set(map, entryInstance);
        assertEquals(CompactMap.LogicalValueType.ENTRY,
                getLogicalValueType.invoke(map));

        // ---------- OBJECT ----------
        // Any non‑null object that is not covered by the above cases
        valField.set(map, "just a plain string");
        assertEquals(CompactMap.LogicalValueType.OBJECT,
                getLogicalValueType.invoke(map));
    }
}
