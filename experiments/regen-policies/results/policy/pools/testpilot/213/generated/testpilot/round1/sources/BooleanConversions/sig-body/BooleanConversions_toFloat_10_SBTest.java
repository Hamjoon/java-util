package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toFloat(Object, Converter)}.
 */
public class BooleanConversions_toFloat_10_SBTest {

    @Test
    public void testToFloat() {
        // Arrange: a mock Converter (not used by the method under test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to Float 1.0f
        Float trueResult = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        assertEquals(Float.valueOf(1.0f), trueResult);

        // Act & Assert: false should map to Float 0.0f
        Float falseResult = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertEquals(Float.valueOf(0.0f), falseResult);

        // Act & Assert: passing a non‑Boolean should throw ClassCastException
        try {
            BooleanConversions.toFloat("not a boolean", mockConverter);
            fail("Expected ClassCastException when converting a non‑Boolean value");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
