package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class BooleanConversions_toFloat_10_SBTest {

    @Test
    public void testToFloat() {
        // Test conversion of Boolean.TRUE
        Float trueResult = BooleanConversions.toFloat(Boolean.TRUE, null);
        assertEquals(Float.valueOf(1.0f), trueResult);

        // Test conversion of Boolean.FALSE
        Float falseResult = BooleanConversions.toFloat(Boolean.FALSE, null);
        assertEquals(Float.valueOf(0.0f), falseResult);

        // Test that a non‑Boolean argument causes a ClassCastException
        try {
            BooleanConversions.toFloat("not a boolean", null);
            fail("Expected ClassCastException when converting a non‑Boolean value");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
