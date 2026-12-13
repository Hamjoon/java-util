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

        // Non‑zero double should be converted using its toString() representation
        Double nonZero = Double.valueOf(123.456);
        assertEquals(nonZero.toString(), NumberConversions.doubleToString(nonZero, null));

        // The Converter argument is ignored – verify no interaction
        Converter mockConverter = Mockito.mock(Converter.class);
        String result = NumberConversions.doubleToString(Double.valueOf(5.0), mockConverter);
        assertEquals("5.0", result);
        // Updated to use the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);

        // Passing a non‑Double object should result in a ClassCastException
        try {
            NumberConversions.doubleToString("not a double", null);
            fail("Expected ClassCastException when passing a non‑Double object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
