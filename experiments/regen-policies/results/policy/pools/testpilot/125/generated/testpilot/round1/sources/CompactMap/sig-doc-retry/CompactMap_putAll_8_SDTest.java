package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#putAll(Map)}.
 */
public class CompactMap_putAll_8_SDTest {

    @Test
    public void testPutAll() {
        // Create a CompactMap with a small compact size so that the transition to
        // regular map storage can be exercised when more entries are added.
        CompactMap<Integer, String> compactMap = new CompactMap<Integer, String>(2);

        // Prepare a source map with more entries than the compact size.
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");

        // Exercise the method under test.
        compactMap.putAll(source);

        // Verify that all entries are present and the size is correct.
        assertEquals("CompactMap should contain all entries after putAll", 3, compactMap.size());
        assertThat(compactMap, Matchers.hasEntry(1, "one"));
        assertThat(compactMap, Matchers.hasEntry(2, "two"));
        assertThat(compactMap, Matchers.hasEntry(3, "three"));

        // Verify that a null argument results in a NullPointerException.
        try {
            compactMap.putAll(null);
            fail("Expected NullPointerException when putAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
