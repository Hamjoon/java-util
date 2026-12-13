package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 */
public class CompactMap_validateAndFinalizeOptions_25_SDTest {

    @Test
    public void testValidateAndFinalizeOptions() {
        // -----------------------------------------------------------------
        // 1) Verify that an illegal compactSize (< 2) causes an exception.
        // -----------------------------------------------------------------
        Map<String, Object> illegalSize = new HashMap<>();
        illegalSize.put(CompactMap.COMPACT_SIZE, 1); // too small

        try {
            CompactMap.validateAndFinalizeOptions(illegalSize);
            fail("Expected IllegalArgumentException because```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#validateAndFinalizeOptions(java.util.Map)}.
 */
public class CompactMap_validateAndFinalizeOptions_25_SDTest {

    @Test
    public void testValidateAndFinalizeOptions() {
        // -----------------------------------------------------------------
        // 1) Verify that an illegal compactSize (< 2) causes an exception.
        // -----------------------------------------------------------------
        Map<String, Object> illegalSize = new HashMap<>();
        illegalSize.put(CompactMap.COMPACT_SIZE, 1); // too small

        try {
            CompactMap.validateAndFinalizeOptions(illegalSize);
            fail("Expected IllegalArgumentException because compactSize < 2");
        } catch (IllegalArgumentException e) {
            // The message should mention the offending option name.
            assertThat(e.getMessage(), Matchers.containsString(CompactMap.COMPACT_SIZE));
        }

        // -----------------------------------------------------------------
        // 2) Verify that a case‑insensitive ordering request rewrites the map type
        //    and stores the original map type under INNER_MAP_TYPE.
        // -----------------------------------------------------------------
        Map<String, Object> opts = new HashMap<>();
        opts.put(CompactMap.COMPACT_SIZE, 4);                     // valid size
        opts.put(CompactMap.MAP_TYPE, HashMap.class);            // base map type
        opts.put(CompactMap.ORDERING, "CASE_INSENSITIVE");       // request case‑insensitive ordering

        // The method should complete without throwing.
        CompactMap.validateAndFinalizeOptions(opts);

        // After validation the MAP_TYPE should no longer be the raw HashMap class.
        Object mapTypeObj = opts.get(CompactMap.MAP_TYPE);
        assertTrue("MAP_TYPE should be a Class instance", mapTypeObj instanceof Class);
        Class<?> mapType = (Class<?>) mapTypeObj;
        assertNotEquals("MAP_TYPE should have been replaced with a case‑insensitive wrapper",
                HashMap.class, mapType);

        // The original map type must be saved under INNER_MAP_TYPE.
        Object innerMapType = opts.get(CompactMap.INNER_MAP_TYPE);
        assertEquals("INNER_MAP_TYPE must retain the original map class",
                HashMap.class, innerMapType);
    }
}
