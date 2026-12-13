package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 */
public class CompactMap_validateAndFinalizeOptions_28_SBDTest {

    @Test
    public void testValidateAndFinalizeOptions() throws Exception {
        // ---------- Successful configuration ----------
        Map<String, Object> opts = new HashMap<>();
        // Provide a valid compactSize > 1
        opts.put(CompactMap.COMPACT_SIZE, 3);
        // Request a case‑insensitive map (caseSensitive = false) with default UNORDERED ordering
        opts.put(CompactMap.CASE_SENSITIVE, false);
        opts.put(CompactMap.ORDERING, CompactMap.UNORDERED);

        // Invoke the method under test
        CompactMap.validateAndFinalizeOptions(opts);

        // The MAP_TYPE should now be CaseInsensitiveMap.class because caseSensitive is false
        assertEquals("MAP_TYPE should be CaseInsensitiveMap when caseSensitive is false",
                CaseInsensitiveMap.class, opts.get(CompactMap.MAP_TYPE));

        // The original map type should be stored under INNER_MAP_TYPE and must NOT be CaseInsensitiveMap
        // Since INNER_MAP_TYPE is a private constant, obtain its key via reflection.
        Field innerMapTypeField = CompactMap.class.getDeclaredField("INNER_MAP_TYPE");
        innerMapTypeField.setAccessible(true);
        String innerMapTypeKey = (String) innerMapTypeField.get(null);

        Object innerMapType = opts.get(innerMapTypeKey);
        assertNotNull("INNER_MAP_TYPE must be set when wrapping with CaseInsensitiveMap", innerMapType);
        assertTrue("INNER_MAP_TYPE should be a Class object", innerMapType instanceof Class);
        assertNotEquals("INNER_MAP_TYPE should not be CaseInsensitiveMap.class",
                CaseInsensitiveMap.class, innerMapType);

        // Verify that the supplied options are retained
        assertEquals("COMPACT_SIZE should remain as supplied", 3, opts.get(CompactMap.COMPACT_SIZE));
        assertEquals("CASE_SENSITIVE should remain as supplied", false, opts.get(CompactMap.CASE_SENSITIVE));

        // ---------- Failure when compactSize is too small ----------
        Map<String, Object> badOpts = new HashMap<>();
        badOpts.put(CompactMap.COMPACT_SIZE, 1); // invalid: less than 2
        badOpts.put(CompactMap.ORDERING, CompactMap.UNORDERED);

        try {
            CompactMap.validateAndFinalizeOptions(badOpts);
            fail("Expected IllegalArgumentException because compactSize < 2");
        } catch (IllegalArgumentException e) {
            // The exception message should mention compactSize
            assertThat(e.getMessage(), Matchers.containsString("compactSize"));
        }
    }
}
