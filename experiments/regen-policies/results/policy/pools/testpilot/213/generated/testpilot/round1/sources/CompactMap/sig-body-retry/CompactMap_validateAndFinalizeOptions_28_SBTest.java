package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_validateAndFinalizeOptions_28_SBTest {

    @Test
    public void testValidateAndFinalizeOptions() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that an illegal compactSize (<2) causes an IllegalArgumentException
        // --------------------------------------------------------------------
        Map<String, Object> optsIllegal = new HashMap<>();
        optsIllegal.put(CompactMap.COMPACT_SIZE, 1); // too small
        try {
            CompactMap.validateAndFinalizeOptions(optsIllegal);
            fail("Expected IllegalArgumentException for compactSize < 2");
        } catch (IllegalArgumentException e) {
            assertEquals("compactSize must be >= 2", e.getMessage());
        }

        // --------------------------------------------------------------------
        // 2. Verify case‑insensitivity handling:
        //    - ordering = UNORDERED
        //    - caseSensitive = false
        //    - compactSize is valid
        //    Expected: MAP_TYPE becomes CaseInsensitiveMap.class and the original
        //    map type is stored under INNER_MAP_TYPE.
        // --------------------------------------------------------------------
        Map<String, Object> optsCaseInsensitive = new HashMap<>();
        optsCaseInsensitive.put(CompactMap.COMPACT_SIZE, 5);
        optsCaseInsensitive.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        optsCaseInsensitive.put(CompactMap.CASE_SENSITIVE, false);
        CompactMap.validateAndFinalizeOptions(optsCaseInsensitive);

        // The original map type for UNORDERED ordering is HashMap (as per CompactMap logic)
        assertEquals(CaseInsensitiveMap.class, optsCaseInsensitive.get(CompactMap.MAP_TYPE));

        // Access the private static field INNER_MAP_TYPE via reflection to obtain its key
        Field innerMapKeyField = CompactMap.class.getDeclaredField("INNER_MAP_TYPE");
        innerMapKeyField.setAccessible(true);
        String innerMapKey = (String) innerMapKeyField.get(null);
        assertEquals(HashMap.class, optsCaseInsensitive.get(innerMapKey));

        assertEquals(5, optsCaseInsensitive.get(CompactMap.COMPACT_SIZE));
        assertEquals(false, optsCaseInsensitive.get(CompactMap.CASE_SENSITIVE));

        // --------------------------------------------------------------------
        // 3. Verify default resolution when options are omitted:
        //    - No COMPACT_SIZE or CASE_SENSITIVE supplied
        //    - ordering = UNORDERED (to avoid ordering‑compatibility checks)
        //    Expected: defaults are inserted, MAP_TYPE defaults to HashMap.class
        // --------------------------------------------------------------------
        Map<String, Object> optsDefaults = new HashMap<>();
        optsDefaults.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        CompactMap.validateAndFinalizeOptions(optsDefaults);

        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, optsDefaults.get(CompactMap.COMPACT_SIZE));
        assertEquals(CompactMap.DEFAULT_CASE_SENSITIVE, optsDefaults.get(CompactMap.CASE_SENSITIVE));
        // For UNORDERED ordering the default map type is HashMap
        assertEquals(HashMap.class, optsDefaults.get(CompactMap.MAP_TYPE));
    }
}
