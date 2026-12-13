package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 */
public class CompactMap_validateAndFinalizeOptions_28_SDTest {

    @Test
    public void testValidateAndFinalizeOptions() {
        // ------------------------------------------------------------
        // 1. A fully‑specified, valid options map – should be accepted
        //    without modification of the supplied values.
        // ------------------------------------------------------------
        Map<String, Object> valid = new HashMap<>();
        valid.put(CompactMap.COMPACT_SIZE, 3);
        valid.put(CompactMap.ORDERING, "insertion");
        valid.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);
        valid.put(CompactMap.MAP_TYPE, HashMap.class);

        CompactMap.validateAndFinalizeOptions(valid);

        assertEquals("compactSize should remain 3", 3, valid.get(CompactMap.COMPACT_SIZE));
        assertEquals("ordering should remain 'insertion'", "insertion", valid.get(CompactMap.ORDERING));
        assertEquals("caseSensitive should remain TRUE", Boolean.TRUE, valid.get(CompactMap.CASE_SENSITIVE));
        assertEquals("mapType should remain HashMap.class", HashMap.class, valid.get(CompactMap.MAP_TYPE));
        // No inner‑map type should be added when case‑sensitivity is true.
        assertFalse("INNER_MAP_TYPE must not be present when caseSensitive is true",
                valid.containsKey(CompactMap.INNER_MAP_TYPE));

        // ------------------------------------------------------------
        // 2. Options that request a case‑insensitive map – the method must
        //    wrap the requested map type and store the original type under
        //    INNER_MAP_TYPE.
        // ------------------------------------------------------------
        Map<String, Object> ci = new HashMap<>();
        ci.put(CompactMap.COMPACT_SIZE, 4);
        ci.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        ci.put(CompactMap.MAP_TYPE, LinkedHashMap.class); // any concrete Map class

        CompactMap.validateAndFinalizeOptions(ci);

        // The original map type must be saved.
        assertTrue("INNER_MAP_TYPE must be present when caseSensitive is false",
                ci.containsKey(CompactMap.INNER_MAP_TYPE));
        assertEquals("INNER_MAP_TYPE should hold the original map class",
                LinkedHashMap.class, ci.get(CompactMap.INNER_MAP_TYPE));

        // The MAP_TYPE entry must now refer to a case‑insensitive wrapper.
        Object wrapper = ci.get(CompactMap.MAP_TYPE);
        assertNotNull("MAP_TYPE must be replaced with a wrapper when caseSensitive is false", wrapper);
        // The wrapper is expected to be a Class object (the wrapper class) or an instance.
        // We only assert that it is *not* the original class we supplied.
        assertNotEquals("MAP_TYPE should no longer be the original map class",
                LinkedHashMap.class, wrapper);

        // ------------------------------------------------------------
        // 3. Invalid configuration – compactSize less than the minimum (2)
        //    must cause an IllegalArgumentException.
        // ------------------------------------------------------------
        Map<String, Object> invalid = new HashMap<>();
        invalid.put(CompactMap.COMPACT_SIZE, 1); // illegal value

        try {
            CompactMap.validateAndFinalizeOptions(invalid);
            fail("Expected IllegalArgumentException for compactSize < 2");
        } catch (IllegalArgumentException expected) {
            // Expected path – verify the message mentions compactSize.
            String msg = expected.getMessage();
            assertTrue("Exception message should mention 'compactSize'",
                    msg != null && msg.toLowerCase().contains("compactsize"));
        }
    }
}
