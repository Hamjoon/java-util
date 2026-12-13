package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // Simple numeric types
        assertEquals(Double.valueOf(5.0), MapConversions.toDouble(5, null));
        assertEquals(Double.valueOf(5.0), MapConversions.toDouble(5L, null));
        assertEquals(Double.valueOf(5.5), MapConversions.toDouble(5.5f, null));
        assertEquals(Double.valueOf(5.5), MapConversions.toDouble(5.5d, null));

        // String that can be parsed as a double
        assertEquals(Double.valueOf(2.5), MapConversions.toDouble("2.5", null));
        assertEquals(Double.valueOf(-3.14), MapConversions.toDouble("-3.14", null));

        // Null input should return null
        assertNull(MapConversions.toDouble(null, null));

        // Non‑numeric string should result in a NumberFormatException (or null depending on implementation)
        try {
            MapConversions.toDouble("not a number", null);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException | IllegalArgumentException ignored) {
            // acceptable – implementation may throw either exception type
        }
    }
}
