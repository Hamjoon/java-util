package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toFloat_9_SBTest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter (the method under test does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various Number subclasses
        assertEquals(42.0f, NumberConversions.toFloat(Integer.valueOf(42), mockConverter), 0.0f);
        assertEquals(3.14f, NumberConversions.toFloat(Double.valueOf(3.14), mockConverter), 0.0f);
        assertEquals(-1.5f, NumberConversions.toFloat(Float.valueOf(-1.5f), mockConverter), 0.0f);
        assertEquals(12345.0f, NumberConversions.toFloat(Long.valueOf(12345L), mockConverter), 0.0f);
        assertEquals(0.0f, NumberConversions.toFloat(Short.valueOf((short)0), mockConverter), 0.0f);
        assertEquals(127.0f, NumberConversions.toFloat(Byte.valueOf((byte)127), mockConverter), 0.0f);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a non‑Number argument results in a ClassCastException
        try {
            NumberConversions.toFloat("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
