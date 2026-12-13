package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class BigDecimalConversions_toString_13_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various BigDecimal inputs exercising stripTrailingZeros() and toPlainString()
        assertEquals("123.45",
                BigDecimalConversions.toString(new BigDecimal("123.4500"), mockConverter));

        assertEquals("0",
                BigDecimalConversions.toString(BigDecimal.ZERO, mockConverter));

        assertEquals("-10.5",
                BigDecimalConversions.toString(new BigDecimal("-10.500"), mockConverter));

        // Large integer – stripTrailingZeros creates a negative scale, toPlainString still yields the full integer
        assertEquals("1000000",
                BigDecimalConversions.toString(new BigDecimal("1000000"), mockConverter));

        // Scientific notation input – after stripping zeros the plain string is a normal decimal
        assertEquals("0.00123",
                BigDecimalConversions.toString(new BigDecimal("1.23E-3"), mockConverter));

        // Verify that a non‑BigDecimal argument results in a ClassCastException
        try {
            BigDecimalConversions.toString("not a BigDecimal", mockConverter);
            fail("Expected ClassCastException when passing a non‑BigDecimal object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }
    }
}
