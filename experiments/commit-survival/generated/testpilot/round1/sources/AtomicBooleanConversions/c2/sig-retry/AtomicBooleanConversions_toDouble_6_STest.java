package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toDouble(Object, Converter)}.
 */
public class AtomicBooleanConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // true atomic boolean should become 1.0
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        Double resultTrue = AtomicBooleanConversions.toDouble(atomicTrue, null);
        assertEquals(Double.valueOf(1.0), resultTrue);

        // false atomic boolean should become 0.0
        AtomicBoolean atomicFalse = new AtomicBoolean(false);
        Double resultFalse = AtomicBooleanConversions.toDouble(atomicFalse, null);
        assertEquals(Double.valueOf(0.0), resultFalse);
    }

    @Test
    public void testToDoubleWithNullInput() {
        try {
            AtomicBooleanConversions.toDouble(null, null);
            fail("Expected NullPointerException when passing null to toDouble");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
