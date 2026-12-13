package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BooleanConversions_toDouble_11_SBTest {

    @Test
    public void testToDouble() {
        // true should map to Double 1.0
        Double trueResult = BooleanConversions.toDouble(Boolean.TRUE, null);
        assertNotNull("Result for true should not be null", trueResult);
        assertEquals("True should convert to 1.0", Double.valueOf(1.0), trueResult);
        // false should map to Double 0.0
        Double falseResult = BooleanConversions.toDouble(Boolean.FALSE, null);
        assertNotNull("Result for false should not be null", falseResult);
        assertEquals("False should convert to 0.0", Double.valueOf(0.0), falseResult);

        // Verify that a non‑Boolean argument throws ClassCastException
        try {
            BooleanConversions.toDouble("not a boolean", null);
            fail("Expected ClassCastException when passing a non‑Boolean object");
        } catch (ClassCastException e) {
            // expected exception
            assertThat(e.getMessage(), Matchers.containsString("java.lang.String"));
        }
    }
}
