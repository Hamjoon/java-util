package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toFloat_9_SBTest {

    @Test
    public void testToFloat() {
        // Create a mock Converter – the method under test should ignore it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Integer input
        float intResult = NumberConversions.toFloat(Integer.valueOf(42), mockConverter);
        assertEquals(42.0f, intResult, 0.0f);

        // 2️⃣ Double input (verify rounding/precision handling)
        float doubleResult = NumberConversions.toFloat(Double.valueOf(3.14159), mockConverter);
        assertEquals(3.14159f, doubleResult, 0.00001f);

        // 3️⃣ Float input (negative value)
        float floatResult = NumberConversions.toFloat(Float.valueOf(-7.5f), mockConverter);
        assertEquals(-7.5f, floatResult, 0.0f);

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);

        // 4️⃣ Non‑Number input should raise a ClassCastException.
        try {
            NumberConversions.toFloat("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected path
        }

        // 5️⃣ Null input should raise a NullPointerException (cast to Number fails).
        try {
            NumberConversions.toFloat(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
