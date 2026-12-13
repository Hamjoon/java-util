package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class NumberConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Arrange: a mock Converter (the method under test does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: various Number implementations are correctly converted to int
        assertEquals(42, NumberConversions.toInt(Integer.valueOf(42), mockConverter));
        assertEquals(123, NumberConversions.toInt(Long.valueOf(123L), mockConverter));
        assertEquals(5, NumberConversions.toInt(Double.valueOf(5.9), mockConverter));      // truncates
        assertEquals(-3, NumberConversions.toInt(Float.valueOf(-3.2f), mockConverter));   // truncates
        assertEquals(7, NumberConversions.toInt(new BigDecimal("7.99"), mockConverter)); // truncates

        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);

        // Verify that a non‑Number argument causes a ClassCastException
        try {
            NumberConversions.toInt("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Verify that a null argument causes a NullPointerException
        try {
            NumberConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
