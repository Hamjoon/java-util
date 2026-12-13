package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests the protected {@code getLogicalValueType()} method of {@link CompactMap}.
 * The test accesses the method via reflection (since it is protected) and verifies
 * that it returns a non‑null enum instance both for an empty map and after
 * inserting a primitive value.
 */
public class CompactMap_getLogicalValueType_18_STest {

    /**
     * Helper that invokes the protected {@code getLogicalValueType()} method on a
     * {@link CompactMap} instance using reflection.
     *
     * @param map the map on which to invoke the method
     * @return the logical value type enum instance
     * @throws Exception if reflection fails
     */
    private static Object invokeGetLogicalValueType(CompactMap<?, ?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("getLogicalValueType");
        assertTrue("Method should be protected", Modifier.isProtected(m.getModifiers()));
        m.setAccessible(true);
        return m.invoke(map);
    }

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Create a fresh CompactMap instance
        CompactMap<String, Object> map = new CompactMap<>();

        // Determine the enum class that represents the logical value type
        Class<?> logicalEnum = null;
        for (Class<?> inner : CompactMap.class.getDeclaredClasses()) {
            if ("LogicalValueType".equals(inner.getSimpleName())) {
                logicalEnum = inner;
                break;
            }
        }
        assertNotNull("CompactMap should contain an inner enum named LogicalValueType", logicalEnum);
        assertTrue("LogicalValueType should be an enum", logicalEnum.isEnum());

        // 1. Verify that a newly created map returns a non‑null enum instance
        Object initialType = invokeGetLogicalValueType(map);
        assertNotNull("Logical value type for an empty map must not be null", initialType);
        assertTrue("Returned value must be an instance of LogicalValueType enum",
                logicalEnum.isInstance(initialType));

        // 2. Add a primitive value and verify the method still returns a non‑null enum instance
        map.put("key1", 42); // primitive wrapper (Integer)
        Object afterPrimitive = invokeGetLogicalValueType(map);
        assertNotNull("Logical value type after adding a primitive must not be null", afterPrimitive);
        assertTrue("Returned value must still be an instance of LogicalValueType enum",
                logicalEnum.isInstance(afterPrimitive));

        // 3. Add a non‑primitive object and verify the method still returns a non‑null enum instance
        map.put("key2", new Object());
        Object afterObject = invokeGetLogicalValueType(map);
        assertNotNull("Logical value type after adding an object must not be null", afterObject);
        assertTrue("Returned value must still be an instance of LogicalValueType enum",
                logicalEnum.isInstance(afterObject));
    }
}
