package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveMap#toString()} implementation.
 */
public class CaseInsensitiveMap_toString_12_STest {

    @Test
    public void testToString() {
        // Empty map should render as {}
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertEquals("{}", map.toString());

        // Insert a key with mixed case and verify the string representation
        map.put("Key", 1);
        assertEquals("{Key=1}", map.toString());

        // Insert the same logical key with a different case – value should be replaced,
        // original key spelling should be preserved in the toString output.
        map.put("kEy", 2);
        String result = map.toString();
        assertEquals("{Key=2}", result);
        // The new case‑variant key must not appear in the string representation
        assertThat(result, Matchers.not(Matchers.containsString("kEy")));
        // Verify that the map still treats the key case‑insensitively (not strictly part of toString,
        // but confirms the map's contract which the toString reflects)
        assertEquals(Integer.valueOf(2), map.get("KEY"));
    }
}
