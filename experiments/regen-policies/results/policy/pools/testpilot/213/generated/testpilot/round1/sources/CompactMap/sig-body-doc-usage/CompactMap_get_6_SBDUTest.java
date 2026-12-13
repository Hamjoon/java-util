package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_get_6_SBDUTest {

    @Test
    public void testGet() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal usage – single entry (size == 1 branch)
        // -----------------------------------------------------------------
        CompactMap<String, String> single = new CompactMap<>();
        single.put("one", "first");
        assertEquals("first", single.get("one"));
        assertNull(single.get("missing"));

        // -----------------------------------------------------------------
        // 2. Normal usage – multiple entries (array representation)
        // -----------------------------------------------------------------
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        // Force the internal representation to an Object[] with 2 key/value pairs
        Object[] entries = new Object[]{"alpha", 1, "beta", 2};
        setPrivateField(arrayMap, "val", entries);
        // ordering defaults to unsorted, so linear scan is used
        assertEquals(Integer.valueOf(2), arrayMap.get("beta"));
        assertNull(arrayMap.get("gamma"));

        // -----------------------------------------------------------------
        // 3. Sorted ordering – binary‑search path
        // -----------------------------------------------------------------
        CompactMap<String, Integer> sortedMap = new CompactMap<>();
        // Sorted keys: "a", "b", "c"
        Object[] sortedEntries = new Object[]{"a", 10, "b", 20, "c", 30};
        setPrivateField(sortedMap, "val", sortedEntries);
        // The ordering field is a String; set it to the constant used for sorted maps
        setPrivateField(sortedMap, "ordering", "sorted");
        // Binary search should locate the key correctly
        assertEquals(Integer.valueOf(20), sortedMap.get("b"));
        assertNull(sortedMap.get("z"));

        // -----------------------------------------------------------------
        // 4. Map representation – size > compactSize
        // -----------------------------------------------------------------
        CompactMap<String, String> mapRep = new CompactMap<>();
        Map<String, String> backing = new HashMap<>();
        backing.put("k1", "v1");
        backing.put("k2", "v2");
        setPrivateField(mapRep, "val", backing);
        // The map representation should delegate to the backing map
        assertEquals("v1", mapRep.get("k1"));
        assertNull(mapRep.get("unknown"));

        // -----------------------------------------------------------------
        // 5. Empty map – EMPTY_MAP constant path
        // -----------------------------------------------------------------
        CompactMap<String, String> empty = new CompactMap<>();
        // Force the EMPTY_MAP sentinel (the actual constant is package‑private;
        // we obtain it via reflection from the class itself)
        Field emptyMapField = CompactMap.class.getDeclaredField("EMPTY_MAP");
        emptyMapField.setAccessible(true);
        Object emptySentinel = emptyMapField.get(null);
        setPrivateField(empty, "val", emptySentinel);
        assertNull(empty.get("anything"));
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = CompactMap.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
