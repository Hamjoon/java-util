package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toBoolean(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBoolean_7_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange – a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        boolean resultTrue = AtomicBooleanConversions.toBoolean(trueAtomic, mockConverter);
        assertTrue("AtomicBoolean true should convert to true", resultTrue);

        // Act & Assert – false value
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        boolean resultFalse = AtomicBooleanConversions.toBoolean(falseAtomic, mockConverter);
        assertFalse("AtomicBoolean false should convert to false", resultFalse);

        // Act & Assert – null argument should throw NullPointerException
        try {
            AtomicBooleanConversions.toBoolean(null, mockConverter);
            fail("Calling toBoolean with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }

        // Act & Assert – non‑AtomicBoolean argument should throw ClassCastException
        try {
            AtomicBooleanConversions.toBoolean("not an atomic boolean", mockConverter);
            fail("Calling toBoolean with a non‑AtomicBoolean should throw ClassCastException");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
