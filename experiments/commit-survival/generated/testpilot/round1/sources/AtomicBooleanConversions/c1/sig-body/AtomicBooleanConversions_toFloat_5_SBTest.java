package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toFloat(Object, Converter)}.
 */
public class AtomicBooleanConversions_toFloat_5_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Float trueResult = AtomicBooleanConversions.toFloat(trueAtomic, mockConverter);
        Float falseResult = AtomicBooleanConversions.toFloat(falseAtomic, mockConverter);

        // Assert
        assertEquals(Float.valueOf(1.0f), trueResult);
        assertEquals(Float.valueOf(0.0f), falseResult);

        // Verify that a non‑AtomicBoolean argument causes a ClassCastException
        try {
            AtomicBooleanConversions.toFloat("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
