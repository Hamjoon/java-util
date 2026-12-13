package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_getLogicalValueType_18_SBTest {

    /**
     * Helper subclass that allows us to inject a custom internal {@code val}
     * field into a {@link CompactMap} instance and expose the protected
     * {@code getLogicalValueType()} method as a public one.
     */
    private static class TestableCompactMap extends CompactMap {
        TestableCompactMap(Object internalVal) {
            try {
                Field f = CompactMap.class.getDeclaredField("val");
                f.setAccessible(true);
                f.set(this, internalVal);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set internal val", e);
            }
        }

        LogicalValueType exposeLogicalValueType() {
            return super.getLogicalValueType();
        }
    }

    @Test
    public void testGetLogicalValueType() throws Exception {
        // 1. ARRAY branch – internal value is an Object[]
        Object[] array = new Object[] { "a", "b" };
        TestableCompactMap mapArray = new TestableCompactMap(array);
        assertEquals("Array should be reported as ARRAY",
                LogicalValueType.ARRAY, mapArray.exposeLogicalValueType());

        // 2. MAP branch – internal value is a Map (size > compactSize)
        Map<String, Integer> innerMap = new HashMap<>();
        innerMap.put("one", 1);
        innerMap.put("two", 2);
        TestableCompactMap mapMap = new TestableCompactMap(innerMap);
        assertEquals("Map should be reported as MAP",
                LogicalValueType.MAP, mapMap.exposeLogicalValueType());

        // 3. EMPTY branch – internal value is CompactMap.EMPTY_MAP (private)
        Field emptyField = CompactMap.class.getDeclaredField("EMPTY_MAP");
        emptyField.setAccessible(true);
        Object emptyMap = emptyField.get(null);
        TestableCompactMap mapEmpty = new TestableCompactMap(emptyMap);
        assertEquals("EMPTY_MAP should be reported as EMPTY",
                LogicalValueType.EMPTY, mapEmpty.exposeLogicalValueType());

        // 4. ENTRY branch – internal value is a CompactMapEntry instance
        // CompactMapEntry is a private static inner class; we create it via reflection.
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.CompactMap$CompactMapEntry");
        Constructor<?> ctor = entryClass.getDeclaredConstructor(Object.class, Object.class);
        ctor.setAccessible(true);
        Object entryInstance = ctor.newInstance("key", "value");
        TestableCompactMap mapEntry = new TestableCompactMap(entryInstance);
        assertEquals("CompactMapEntry should be reported as ENTRY",
                LogicalValueType.ENTRY, mapEntry.exposeLogicalValueType());

        // 5. OBJECT branch – any other object (size == 1 but not an entry)
        String simpleObject = "just a string";
        TestableCompactMap mapObject = new TestableCompactMap(simpleObject);
        assertEquals("Non‑entry object should be reported as OBJECT",
                LogicalValueType.OBJECT, mapObject.exposeLogicalValueType());
    }
}
