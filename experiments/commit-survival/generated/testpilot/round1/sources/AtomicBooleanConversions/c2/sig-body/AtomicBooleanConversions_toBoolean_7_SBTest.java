package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toBoolean(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBoolean_7_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange – a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value
        AtomicBoolean trueAb = new AtomicBoolean(true);
        boolean resultTrue = AtomicBooleanConversions.toBoolean(trueAb, mockConverter);
        assertTrue("AtomicBoolean true should convert to true", resultTrue);

        // Act & Assert – false value
        AtomicBoolean falseAb = new AtomicBoolean(false);
        boolean resultFalse = AtomicBooleanConversions.toBoolean(falseAb, mockConverter);
        assertFalse("AtomicBoolean false should convert to false", resultFalse);

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – non‑AtomicBoolean input should throw ClassCastException
        try {
            AtomicBooleanConversions.toBoolean("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
