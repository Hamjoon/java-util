package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for the protected {@code getLogicalValueType()} method of {@link CompactMap}.
 * The test accesses the method via a package‑local subclass that exposes it publicly.
 */
public class CompactMap_getLogicalValueType_16_SBDTest {

    /** Simple subclass that makes the protected method visible to the test. */
    static class TestCompactMap<K, V> extends CompactMap<K, V> {
        /** Exposes the protected {@code getLogicalValueType()} for testing. */
        public CompactMap.LogicalValueType exposeLogicalValueType() {
            return super.getLogicalValueType();
        }
    }

    @Test
    public void testGetLogicalValueType() throws Exception {
        TestCompactMap<Object, Object> map = new TestCompactMap<>();

        // -----------------------------------------------------------------
        // 1. EMPTY state – a newly created map should be EMPTY.
        // -----------------------------------------------------------------
        assertEquals("Empty map should report EMPTY",
                CompactMap.LogicalValueType.EMPTY,
                map.exposeLogicalValueType());

        // -----------------------------------------------------------------
        // 2. OBJECT state – force the internal 'val' to a plain Object.
        // -----------------------------------------------------------------
        setInternalVal(map, new Object());
        assertEquals("Plain object should report OBJECT",
                CompactMap.LogicalValueType.OBJECT,
                map.exposeLogicalValueType());

        // -----------------------------------------------------------------
        // 3. ENTRY state – a single map entry results in a CompactMapEntry.
        // -----------------------------------------------------------------
        map.clear();                     // reset to clean state
        map.put("key", "value");         // one entry => ENTRY
        assertEquals("Single entry should report ENTRY",
                CompactMap.LogicalValueType.ENTRY,
                map.exposeLogicalValueType());

        // -----------------------------------------------------------------
        // 4. MAP state – more than the compact size forces a backing Map.
        // -----------------------------------------------------------------
        map.clear();
        // Insert entries until the internal representation switches to MAP.
        // The exact threshold is implementation‑specific; we keep adding
        // entries until we observe MAP (with a safety limit to avoid an infinite loop).
        for (int i = 0; i < 200; i++) {
            map.put("k" + i, i);
            if (map.exposeLogicalValueType() == CompactMap.LogicalValueType.MAP) {
                break;
            }
        }
        assertEquals("Backing map should report MAP",
                CompactMap.LogicalValueType.MAP,
                map.exposeLogicalValueType());

        // -----------------------------------------------------------------
        // 5. ARRAY state – force the internal 'val' to an Object[].
        // -----------------------------------------------------------------
        // Use reflection to replace the internal storage with an array.
        setInternalVal(map, new Object[2]);   // size 2 is enough to be recognised as ARRAY
        assertEquals("Object array should report ARRAY",
                CompactMap.LogicalValueType.ARRAY,
                map.exposeLogicalValueType());
    }

    /**
     * Utility that uses reflection to set the private {@code val} field of {@link CompactMap}.
     *
     * @param map   the map whose internal storage is to be altered
     * @param value the value to assign to the {@code val} field
     * @throws Exception if reflection fails
     */
    private static void setInternalVal(CompactMap<?, ?> map, Object value) throws Exception {
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(map, value);
    }
}
