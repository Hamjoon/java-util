package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_doubleToString_14_SBTest {

    @Test
    public void testDoubleToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Zero value should be converted to the literal "0"
        assertEquals("0", NumberConversions.doubleToString(Double.valueOf(0.0), mockConverter));

        // Non‑zero value should be delegated to Double.toString()
        Double nonZero = Double.valueOf(3.14);
        assertEquals(nonZero.toString(), NumberConversions.doubleToString(nonZero, mockConverter));

        // NaN is not equal to 0d, so it should be returned via toString()
        Double nan = Double.NaN;
        assertEquals("NaN", NumberConversions.doubleToString(nan, mockConverter));

        // Passing a non‑Double object should result in a ClassCastException
        try {
            NumberConversions.doubleToString(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
