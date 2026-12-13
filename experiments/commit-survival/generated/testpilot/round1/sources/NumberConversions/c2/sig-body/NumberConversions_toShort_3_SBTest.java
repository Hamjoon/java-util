package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter (not used by the method)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Integer within short range
        Integer intVal = 12345;
        short result = NumberConversions.toShort(intVal, mockConverter);
        assertEquals((short)12345, result);

        // 2. Long that overflows short range
        Long longVal = 40000L; // 40000 - 65536 = -25536
        result = NumberConversions.toShort(longVal, mockConverter);
        assertEquals((short)40000, result); // expected overflowed value

        // 3. Double with fractional part (truncates toward zero)
        Double doubleVal = 12.34;
        result = NumberConversions.toShort(doubleVal, mockConverter);
        assertEquals((short)12, result);

        // 4. Null argument should throw NullPointerException
        try {
            NumberConversions.toShort(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Non‑Number argument should throw ClassCastException
        try {
            NumberConversions.toShort("123", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
