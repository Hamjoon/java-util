package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toFloat(Object, Converter)}.
 */
public class BooleanConversions_toFloat_10_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true should map to 1.0f
        Float resultTrue = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        assertEquals(Float.valueOf(1.0f), resultTrue);

        // Act & Assert – false should map to 0.0f
        Float resultFalse = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertEquals(Float.valueOf(0.0f), resultFalse);

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toFloat(Integer.valueOf(1), mockConverter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException e) {
            // expected
        }

        // Act & Assert – null input should throw NullPointerException (unboxing null)
        try {
            BooleanConversions.toFloat(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
