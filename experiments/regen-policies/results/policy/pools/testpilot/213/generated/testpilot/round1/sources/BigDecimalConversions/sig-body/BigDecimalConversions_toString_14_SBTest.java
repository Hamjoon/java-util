package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class BigDecimalConversions_toString_14_SBTest {

    @Test
    public void testToString() {
        // Create a mock Converter – it is not used by the method but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // Normal conversions – trailing zeros should be stripped and plain string returned
        assertEquals("123.45", BigDecimalConversions.toString(new BigDecimal("123.4500"), converter));
        assertEquals("0",      BigDecimalConversions.toString(new BigDecimal("0.0000"),   converter));
        assertEquals("1000",   BigDecimalConversions.toString(new BigDecimal("1000"),    converter));
        assertEquals("-12.34", BigDecimalConversions.toString(new BigDecimal("-12.3400"),converter));
        assertEquals("1000",   BigDecimalConversions.toString(new BigDecimal("1E+3"),   converter));

        // Passing a non‑BigDecimal should result in a ClassCastException
        try {
            BigDecimalConversions.toString("not a bigdecimal", converter);
            fail("Expected ClassCastException when input is not a BigDecimal");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Passing null should result in a NullPointerException (cast yields null, then .stripTrailingZeros())
        try {
            BigDecimalConversions.toString(null, converter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
