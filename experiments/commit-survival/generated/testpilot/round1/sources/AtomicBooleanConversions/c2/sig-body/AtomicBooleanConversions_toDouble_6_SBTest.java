package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: create AtomicBoolean instances for true and false
        AtomicBoolean trueVal = new AtomicBoolean(true);
        AtomicBoolean falseVal = new AtomicBoolean(false);

        // Act: invoke the conversion (converter argument is not used in the implementation)
        Double resultTrue = AtomicBooleanConversions.toDouble(trueVal, null);
        Double resultFalse = AtomicBooleanConversions.toDouble(falseVal, null);

        // Assert: verify correct Double values are returned
        assertEquals(Double.valueOf(1.0), resultTrue);
        assertEquals(Double.valueOf(0.0), resultFalse);

        // Additional check: passing a non‑AtomicBoolean should result in a ClassCastException
        try {
            AtomicBooleanConversions.toDouble("not an AtomicBoolean", null);
            fail("Expected ClassCastException when passing an incompatible type");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
