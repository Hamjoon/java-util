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

        // NOTE: The original test attempted to verify the OBJECT state via a
        // putValue(Object) method that is not present in the current library
        // version. Since the method does not exist, the test for the OBJECT
        // state has been omitted to keep the test compilable and focused on
        // the states that are guaranteed to be supported.
    }
}
