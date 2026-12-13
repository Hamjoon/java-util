package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class AtomicBooleanConversions_toDouble_6_STest {

    @Test
    public void testToDoubleTrueAndFalse() {
        // true should become 1.0
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        Double trueResult = AtomicBooleanConversions.toDouble(trueAtomic, null);
        assertEquals(Double.valueOf(1.0), trueResult);

        // false should become 0.0
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Double falseResult = AtomicBooleanConversions.toDouble(falseAtomic, null);
        assertEquals(Double.valueOf(0.0), falseResult);
    }

    @Test
    public void testToDoubleNullInputThrowsNPE() {
        // The current implementation throws a NullPointerException for null input.
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toDouble(null, null));
    }
}
