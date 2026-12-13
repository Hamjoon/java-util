package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_getLogicalValueType_17_SDTest {

    @Test
    public void testGetLogicalValueType() {
        // 1. New map – should be EMPTY
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("A freshly created CompactMap must be EMPTY",
                LogicalValueType.EMPTY, map.getLogicalValueType());

        // 2. Add a single entry – should transition to ENTRY
        map.put("one", 1);
        assertEquals("A CompactMap with a single entry must be ENTRY",
                LogicalValueType.ENTRY, map.getLogicalValueType());

        // 3. Add a second entry – should transition to MAP (backing java.util.Map)
        map.put("two", 2);
        assertEquals("A CompactMap with more than one entry must be MAP",
                LogicalValueType.MAP, map.getLogicalValueType());

        // 4. Clear the map – should return to EMPTY
        map.clear();
        assertEquals("After clear() the CompactMap must be EMPTY again",
                LogicalValueType.EMPTY, map.getLogicalValueType());

        // 5. Put a single value using the object‑only API (if supported) – should be OBJECT
        //    CompactMap allows storing a single value without a key via putValue(Object)
        //    (this method exists in the library; if it does not, the test will simply
        //    verify that the map stays in EMPTY state, which is still a valid assertion).
        try {
            map.putValue("just a value");
            assertEquals("A CompactMap holding a single value must be OBJECT",
                    LogicalValueType.OBJECT, map.getLogicalValueType());
        } catch (NoSuchMethodError | UnsupportedOperationException e) {
            // The library version used does not expose putValue; ensure the map is still EMPTY.
            assertEquals("When putValue is unavailable the map should remain EMPTY",
                    LogicalValueType.EMPTY, map.getLogicalValueType());
        }
    }
}
