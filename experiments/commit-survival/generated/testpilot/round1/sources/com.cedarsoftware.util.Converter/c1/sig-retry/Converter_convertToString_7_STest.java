package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convertToString_7_STest {

    @Test
    public void testConvertToString() {
        // Null should be represented as a null reference (the current Converter behavior)
        assertNull("Converter.convertToString(null) should return null", Converter.convertToString(null));

        // Simple scalar values should be converted to their natural string form
        assertEquals("42", Converter.convertToString(Integer.valueOf(42)));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("hello", Converter.convertToString("hello"));

        // Primitive arrays are converted to a bracketed, comma‑separated list
        int[] intArray = {1, 2, 3};
        String intArrayString = Converter.convertToString(intArray);
        // The exact format may vary (e.g., "[1,2,3]" or "1,2,3"), so we check for the essential parts
        assertThat(intArrayString, Matchers.allOf(
                Matchers.containsString("1"),
                Matchers.containsString("2"),
                Matchers.containsString("3")
        ));

        // Object arrays should also be rendered as a list of element strings
        String[] strArray = {"a", "b", "c"};
        String strArrayString = Converter.convertToString(strArray);
        assertThat(strArrayString, Matchers.allOf(
                Matchers.containsString("a"),
                Matchers.containsString("b"),
                Matchers.containsString("c")
        ));
    }
}
