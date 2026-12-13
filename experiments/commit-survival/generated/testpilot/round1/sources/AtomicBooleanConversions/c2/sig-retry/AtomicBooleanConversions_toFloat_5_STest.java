package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class AtomicBooleanConversions_toFloat_5_STest {

    @Test
    public void testToFloat() {
        // true should convert to 1.0f
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Float trueResult = AtomicBooleanConversions.toFloat(trueAb, null);
        assertNotNull("Result for true AtomicBoolean should not be null", trueResult);
        assertEquals("True AtomicBoolean should convert to 1.0f", Float.valueOf(1.0f), trueResult);

        // false should convert to 0.0f
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Float falseResult = AtomicBooleanConversions.toFloat(falseAb, null);
        assertNotNull("Result for false AtomicBoolean should not be null", falseResult);
        assertEquals("False AtomicBoolean should convert to 0.0f", Float.valueOf(0.0f), falseResult);

        // null input should throw NullPointerException (method does not handle null gracefully)
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toFloat(null, null));
    }
}
