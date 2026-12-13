package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToInt_WithBooleanValues() {
        // 1. Direct Boolean conversion – true should become 1, false should become 0
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, null);
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, null);
        assertEquals(Integer.valueOf(1), trueResult);
        assertEquals(Integer.valueOf(0), falseResult);
    }

    @Test
    public void testToInt_WithNonBooleanValues_ShouldThrowClassCastException() {
        // 2. Non‑Boolean values are *not* delegated – the implementation casts directly to Boolean
        //    and therefore throws a ClassCastException. The test verifies this behaviour.

        Converter mockConverter = mock(Converter.class);
        // No stubbing is required because the method never reaches the converter.

        // Verify that a String causes a ClassCastException
        try {
            BooleanConversions.toInt("yes", mockConverter);
            fail("Expected ClassCastException for String input");
        } catch (ClassCastException e) {
            // expected
        }

        // Verify that a Double causes a ClassCastException
        try {
            BooleanConversions.toInt(3.14, mockConverter);
            fail("Expected ClassCastException for Double input");
        } catch (ClassCastException e) {
            // expected
        }

        // The mock converter should never have been invoked
        verifyZeroInteractions(mockConverter);
    }
}
