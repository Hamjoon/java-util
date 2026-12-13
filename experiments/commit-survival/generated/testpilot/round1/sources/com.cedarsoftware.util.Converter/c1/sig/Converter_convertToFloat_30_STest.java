package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_STest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull("convertToFloat(null) should return null", Converter.convertToFloat(null));

        // Integer input
        Float fromInt = Converter.convertToFloat(Integer.valueOf(10));
        assertNotNull("Result from Integer should not be null", fromInt);
        assertEquals("Integer 10 should become Float 10.0f", Float.valueOf(10f), fromInt);

        // Double input
        Float fromDouble = Converter.convertToFloat(Double.valueOf(3.14));
        assertNotNull("Result from Double should not be null", fromDouble);
        assertEquals("Double 3.14 should become Float 3.14f", Float.valueOf(3.14f), fromDouble);

        // String numeric input (plain)
        Float fromString = Converter.convertToFloat("2.5");
        assertNotNull("Result from numeric String should not be null", fromString);
        assertEquals("String \"2.5\" should become Float 2.5f", Float.valueOf(2.5f), fromString);

        // String numeric input with surrounding whitespace
        Float fromStringWs = Converter.convertToFloat(" 7 ");
        assertNotNull("Result from whitespace‑padded String should not be null", fromStringWs);
        assertEquals("String \" 7 \" should become Float 7.0f", Float.valueOf(7f), fromStringWs);

        // Invalid String should cause a NumberFormatException (or IllegalArgumentException)
        try {
            Converter.convertToFloat("not-a-number");
            fail("Expected an exception when converting a non‑numeric String");
        } catch (Exception e) {
            // Accept either NumberFormatException or IllegalArgumentException as the contract‑defined failure
            assertTrue("Exception should be NumberFormatException or IllegalArgumentException",
                    e instanceof NumberFormatException || e instanceof IllegalArgumentException);
        }
    }
}
