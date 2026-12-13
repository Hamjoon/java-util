package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;

public class NumberConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various Number subclasses are correctly converted
        assertEquals(5, NumberConversions.toInt(Integer.valueOf(5), mockConverter));
        assertEquals(123, NumberConversions.toInt(Long.valueOf(123L), mockConverter));
        assertEquals(3, NumberConversions.toInt(Double.valueOf(3.9), mockConverter)); // truncates
        assertEquals(-7, NumberConversions.toInt(new BigDecimal("-7.2"), mockConverter)); // truncates
        assertEquals(42, NumberConversions.toInt(new BigInteger("42"), mockConverter));

        // Act & Assert – null argument should throw NullPointerException
        try {
            NumberConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // Act & Assert – non‑Number argument should throw ClassCastException
        try {
            NumberConversions.toInt("not a number", mockConverter);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected
        }

        // Verify – the Converter is never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
