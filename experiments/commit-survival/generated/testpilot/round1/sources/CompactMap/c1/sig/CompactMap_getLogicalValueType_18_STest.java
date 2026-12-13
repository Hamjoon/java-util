package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getLogicalValueType_18_STest {

    /**
     * Subclass that makes the protected {@code getLogicalValueType()} method visible for testing.
     */
    private static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        public CompactMap.LogicalValueType exposeLogicalValueType() {
            return super.getLogicalValueType();
        }
    }

    /** Simple POJO used to verify OBJECT logical type detection. */
    private static class Dummy {
        private final int id = 1;
    }

    @Test
    public void testGetLogicalValueType() {
        // 1. Empty map – should be UNKNOWN
        TestableCompactMap<String, Object> emptyMap = new TestableCompactMap<>();
        assertEquals("Empty map should report UNKNOWN logical value type",
                CompactMap.LogicalValueType.UNKNOWN,
                emptyMap.exposeLogicalValueType());

        // 2. Map with a JSON‑primitive value (String) – should be PRIMITIVE
        TestableCompactMap<String, Object> primitiveMap = new TestableCompactMap<>();
        primitiveMap.put("key", "value");
        assertEquals("Map with a String should report PRIMITIVE logical value type",
                CompactMap.LogicalValueType.PRIMITIVE,
                primitiveMap.exposeLogicalValueType());

        // 3. Map with a user‑defined object – should be OBJECT
        TestableCompactMap<String, Object> objectMap = new TestableCompactMap<>();
        objectMap.put("obj", new Dummy());
        assertEquals("Map with a custom object should report OBJECT logical value type",
                CompactMap.LogicalValueType.OBJECT,
                objectMap.exposeLogicalValueType());

        // 4. Map with a null value – should be NULL
        TestableCompactMap<String, Object> nullMap = new TestableCompactMap<>();
        nullMap.put("nullKey", null);
        assertEquals("Map with a null value should report NULL logical value type",
                CompactMap.LogicalValueType.NULL,
                nullMap.exposeLogicalValueType());
    }
}
