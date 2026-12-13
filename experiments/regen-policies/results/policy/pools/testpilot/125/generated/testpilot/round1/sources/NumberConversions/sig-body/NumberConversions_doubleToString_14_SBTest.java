package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_doubleToString_14_SBTest {

    @Test
    public void testDoubleToString() {
        // Zero value should be converted to the literal "0"
        assertEquals("0", NumberConversions.doubleToString(Double.valueOf(0.0), null));

        // Negative zero is considered equal to zero and should also return "0"
        assertEquals("0", NumberConversions.doubleToString(Double.valueOf(-0.0), null));

        // Non‑zero double should be delegated to Double.toString()
        Double nonZero = Double.valueOf(123.456);
        assertEquals(nonZero.toString(), NumberConversions.doubleToString(nonZero, null));

        // The Converter argument is ignored – using a mock to prove it has no effect
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals("0", NumberConversions.doubleToString(Double.valueOf(0.0), mockConverter));
        assertEquals(nonZero.toString(), NumberConversions.doubleToString(nonZero, mockConverter));

        // Passing a non‑Double object should result in a ClassCastException
        try {
            NumberConversions.doubleToString(Integer.valueOf(5), null);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
