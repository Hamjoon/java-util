package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;

/**
 * Tests the {@link CompactMap#isDefaultCompactMap()} method.
 *
 * The test verifies that a freshly‑constructed {@code CompactMap} reports
 * {@code true} for the default configuration and that a map with any
 * overridden characteristic reports {@code false}.
 */
public class CompactMap_isDefaultCompactMap_1_SBTest {

    @Test
    public void testIsDefaultCompactMap() {
        // 1. The default instance should be recognised as the default CompactMap.
        CompactMap<String, String> defaultMap = new CompactMap<>();
        assertTrue("A newly created CompactMap should be the default configuration",
                defaultMap.isDefaultCompactMap());

        // 2. Override a single property (compactSize) so the map is no longer default.
        //    Because isDefaultCompactMap() uses the overridable methods, changing any
        //    one of them is sufficient to make the method return false.
        CompactMap<String, String> nonDefaultMap = new CompactMap<String, String>() {
            @Override
            public int compactSize() {
                // The library default is 50; return a different value.
                return 10;
            }

            // The remaining methods delegate to the super implementation so that
            // only the compactSize check fails.
            @Override
            public boolean isCaseInsensitive() {
                return super.isCaseInsensitive();
            }

            @Override
            public String getOrdering() {
                return super.getOrdering();
            }

            @Override
            public String getSingleValueKey() {
                return super.getSingleValueKey();
            }

            @Override
            public java.util.Map<String, String> getNewMap() {
                return super.getNewMap();
            }
        };

        assertFalse("A CompactMap with a non‑default compactSize must not be considered default",
                nonDefaultMap.isDefaultCompactMap());

        // 3. As an extra safety check, verify that the backing map of the default
        //    instance is indeed a HashMap (the condition used inside the method).
        assertEquals("The backing map of a default CompactMap should be a HashMap",
                HashMap.class, defaultMap.getNewMap().getClass());
    }
}
