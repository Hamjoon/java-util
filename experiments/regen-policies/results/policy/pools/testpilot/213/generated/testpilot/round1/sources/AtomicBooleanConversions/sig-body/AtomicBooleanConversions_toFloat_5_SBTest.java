package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toFloat(Object, Converter)}.
 */
public class AtomicBooleanConversions_toFloat_5_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        AtomicBoolean trueVal = new AtomicBoolean(true);
        AtomicBoolean falseVal = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method

        // Act
        Float resultTrue = AtomicBooleanConversions.toFloat(trueVal, mockConverter);
        Float resultFalse = AtomicBooleanConversions.toFloat(falseVal, mockConverter);

        // Assert
        assertEquals(Float.valueOf(1.0f), resultTrue);
        assertEquals(Float.valueOf(0.0f), resultFalse);

        // Verify that a non‑AtomicBoolean argument results in a ClassCastException
        try {
            AtomicBooleanConversions.toFloat("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean argument");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
