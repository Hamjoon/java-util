package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toFloat(Object, Converter)}.
 */
public class AtomicBooleanConversions_toFloat_5_STest {

    @Test
    public void testToFloat() {
        // true should be converted to 1.0f
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Float trueResult = AtomicBooleanConversions.toFloat(trueAb, null);
        assertNotNull("Result for true AtomicBoolean should not be null", trueResult);
        assertEquals("True AtomicBoolean should convert to 1.0f", Float.valueOf(1.0f), trueResult);

        // false should be converted to 0.0f
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Float falseResult = AtomicBooleanConversions.toFloat(falseAb, null);
        assertNotNull("Result for false AtomicBoolean should not be null", falseResult);
        assertEquals("False AtomicBoolean should convert to 0.0f", Float.valueOf(0.0f), falseResult);

        // null input should return null (graceful handling)
        Float nullResult = AtomicBooleanConversions.toFloat(null, null);
        assertNull("Null input should result in null output", nullResult);
    }
}
