package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toDouble_11_SBTest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true should map to 1.0
        Double trueResult = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        assertEquals(Double.valueOf(1.0), trueResult);

        // Act & Assert – false should map to 0.0
        Double falseResult = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);
        assertEquals(Double.valueOf(0.0), falseResult);

        // Act & Assert – null should throw NullPointerException (unboxing null)
        try {
            BooleanConversions.toDouble(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toDouble("true", mockConverter);
            fail("Expected ClassCastException when input is not a Boolean");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
