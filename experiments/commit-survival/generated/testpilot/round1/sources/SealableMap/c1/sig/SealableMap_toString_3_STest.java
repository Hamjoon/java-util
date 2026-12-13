package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableMap#toString()} implementation.
 */
public class SealableMap_toString_3_STest {

    @Test
    public void testToString() {
        // Create a SealableMap and populate it with a few entries.
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify that the string representation contains each entry in the expected format.
        String representation = map.toString();
        assertThat("String representation should contain the entry alpha=1",
                representation, Matchers.containsString("alpha=1"));
        assertThat("String representation should contain the entry beta=2",
                representation, Matchers.containsString("beta=2"));
        assertThat("String representation should contain the entry gamma=3",
                representation, Matchers.containsString("gamma=3"));

        // Seal the map and ensure that toString still reflects the same content.
        map.seal();
        String sealedRepresentation = map.toString();
        assertEquals("Sealing the map should not change its string representation",
                representation, sealedRepresentation);
    }
}
