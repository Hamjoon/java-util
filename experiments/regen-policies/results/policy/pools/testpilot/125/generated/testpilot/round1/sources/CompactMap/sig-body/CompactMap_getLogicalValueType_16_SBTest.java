package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code getLogicalValueType()} method of {@link CompactMap}.
 * The test creates a subclass that exposes the method and manipulates the internal
 * {@code val} field via reflection to force each logical branch.
 */
public class CompactMap_getLogicalValueType_16_SBTest {

    /** Simple subclass that makes the protected method public for testing. */
    private static class TestableCompactMap extends CompactMap {
        public TestableCompactMap() {
            super();
        }

        public CompactMap.LogicalValueType exposeGetLogicalValueType() {
            return super.getLogicalValueType();
        }
    }

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Create an instance we can manipulate
        TestableCompactMap map = new TestableCompactMap();

        // Access the private 'val' field of CompactMap
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);

        // 1. ARRAY case – val is an Object[]
        Object[] arrayVal = new Object[] { "one", "two" };
        valField.set(map, arrayVal);
        assertEquals("ARRAY logical type expected",
                CompactMap.LogicalValueType.ARRAY,
                map.exposeGetLogicalValueType());

        // 2. MAP case – val is a Map (size > compactSize)
        Map<String, String> innerMap = new HashMap<>();
        innerMap.put("k", "v");
        valField.set(map, innerMap);
        assertEquals("MAP logical type expected",
                CompactMap.LogicalValueType.MAP,
                map.exposeGetLogicalValueType());

        // 3. EMPTY case – val equals CompactMap.EMPTY_MAP
        Field emptyMapField = CompactMap.class.getDeclaredField("EMPTY_MAP");
        emptyMapField.setAccessible(true);
        Object emptyMap = emptyMapField.get(null);
        valField.set(map, emptyMap);
        assertEquals("EMPTY logical type expected",
                CompactMap.LogicalValueType.EMPTY,
                map.exposeGetLogicalValueType());

        // 4. ENTRY case – val is a CompactMapEntry instance
        // Locate the inner class CompactMapEntry
        Class<?> entryClass = null;
        for (Class<?> c : CompactMap.class.getDeclaredClasses()) {
            if ("CompactMapEntry".equals(c.getSimpleName())) {
                entryClass = c;
                break;
            }
        }
        assertNotNull("CompactMapEntry inner class should exist", entryClass);
        // CompactMapEntry likely has a constructor (Object key, Object value)
        Object entryInstance = entryClass.getDeclaredConstructor(Object.class, Object.class)
                                         .newInstance("key", "value");
        valField.set(map, entryInstance);
        assertEquals("ENTRY logical type expected",
                CompactMap.LogicalValueType.ENTRY,
                map.exposeGetLogicalValueType());

        // 5. OBJECT case – any other object (size == 1 but not an entry)
        Object someObject = new Object();
        valField.set(map, someObject);
        assertEquals("OBJECT logical type expected",
                CompactMap.LogicalValueType.OBJECT,
                map.exposeGetLogicalValueType());
    }
}
