package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code size()} method of {@link CompactMap}.
 * The test manipulates the internal {@code val} field via reflection to
 * exercise all branches of the implementation:
 * <ul>
 *   <li>EMPTY_MAP sentinel → size 0</li>
 *   <li>non‑array, non‑map, non‑EMPTY_MAP value → size 1</li>
 *   <li>Object[] representation → size = array.length / 2</li>
 *   <li>Map representation → size = map.size()</li>
 * </ul>
 */
public class CompactMap_size_1_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create a CompactMap instance (any constructor works – we will overwrite its internal state)
        CompactMap<Object, Object> cm = new CompactMap<>();

        // Access the private fields we need to manipulate
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        Field emptyMapField = CompactMap.class.getDeclaredField("EMPTY_MAP");
        emptyMapField.setAccessible(true);
        Object emptyMapSentinel = emptyMapField.get(null);

        // -----------------------------------------------------------------
        // 1. EMPTY_MAP sentinel → size should be 0
        // -----------------------------------------------------------------
        valField.set(cm, emptyMapSentinel);
        assertEquals("Size should be 0 for EMPTY_MAP sentinel", 0, cm.size());

        // -----------------------------------------------------------------
        // 2. Non‑array, non‑map, non‑EMPTY_MAP value → size should be 1
        // -----------------------------------------------------------------
        valField.set(cm, new Object()); // any plain object
        assertEquals("Size should be 1 for a single non‑collection value", 1, cm.size());

        // -----------------------------------------------------------------
        // 3. Object[] representation → size = length / 2
        // -----------------------------------------------------------------
        // For a logical size of 3 we need an array of length 6 (because size() does length >> 1)
        Object[] arrayVal = new Object[6];
        // Populate the array with dummy key/value pairs (not required for size logic)
        for (int i = 0; i < arrayVal.length; i++) {
            arrayVal[i] = null;
        }
        valField.set(cm, arrayVal);
        assertEquals("Size should be array length / 2", 3, cm.size());

        // -----------------------------------------------------------------
        // 4. Map representation → size = map.size()
        // -----------------------------------------------------------------
        Map<String, Integer> backingMap = new HashMap<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        backingMap.put("d", 4);
        backingMap.put("e", 5);
        valField.set(cm, backingMap);
        assertEquals("Size should match the backing map's size", 5, cm.size());
    }
}
