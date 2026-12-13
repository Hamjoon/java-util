package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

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

    /**
     * Creates an instance of the inner class {@code CompactMapEntry}. The exact constructor
     * signature may change between library versions, therefore we locate the constructor
     * with the fewest parameters and supply dummy values for each argument.
     */
    private static Object createCompactMapEntryInstance() throws Exception {
        Class<?> entryClass = null;
        for (Class<?> c : CompactMap.class.getDeclaredClasses()) {
            if ("CompactMapEntry".equals(c.getSimpleName())) {
                entryClass = c;
                break;
            }
        }
        assertNotNull("CompactMapEntry inner class should exist", entryClass);

        // Find the constructor with the smallest number of parameters
        Constructor<?>[] ctors = entryClass.getDeclaredConstructors();
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : ctors) {
            if (targetCtor == null || ctor.getParameterCount() < targetCtor.getParameterCount()) {
                targetCtor = ctor;
            }
        }
        assertNotNull("CompactMapEntry should have at least one constructor", targetCtor);
        targetCtor.setAccessible(true);

        // Build dummy arguments matching the constructor's parameter types
        Class<?>[] paramTypes = targetCtor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (p.isPrimitive()) {
                if (p == boolean.class) args[i] = false;
                else if (p == byte.class) args[i] = (byte) 0;
                else if (p == short.class) args[i] = (short) 0;
                else if (p == int.class) args[i] = 0;
                else if (p == long.class) args[i] = 0L;
                else if (p == char.class) args[i] = '\0';
                else if (p == float.class) args[i] = 0f;
                else if (p == double.class) args[i] = 0d;
            } else {
                // For object parameters we can safely use null, except for the key/value
                // which we set to simple strings to make the instance meaningful.
                if (i == 0) args[i] = "key";
                else if (i == 1) args[i] = "value";
                else args[i] = null;
            }
        }

        return targetCtor.newInstance(args);
    }

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Create an instance we can manipulate
        TestableCompactMap map = new TestableCompactMap();

        // Access the private 'val' field of CompactMap
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);

        // 1. ARRAY case – val is an Object[]
        Object[] arrayVal = new Object[]{"one", "two"};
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
        Object entryInstance = createCompactMapEntryInstance();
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
