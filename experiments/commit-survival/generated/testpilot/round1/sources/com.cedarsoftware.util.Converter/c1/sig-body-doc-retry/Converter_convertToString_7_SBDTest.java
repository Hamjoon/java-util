package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_7_SBDTest {

    /** Simple POJO used to verify that the Converter falls back to the object's
     *  {@code toString()} implementation when no explicit conversion rule exists. */
    static class Dummy {
        @Override
        public String toString() {
            return "DummyString";
        }
    }

    @Test
    public void testConvertToString() {
        // 1. Null input must produce null output.
        assertNull("convertToString(null) should return null", Converter.convertToString(null));

        // 2. Primitive wrapper types are converted via their standard toString().
        assertEquals("123", Converter.convertToString(123));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("45.67", Converter.convertToString(45.67));

        // 3. An array should be converted to a readable representation.
        //    Use an Object array (Integer[]) because the current Converter implementation
        //    does not support primitive arrays (e.g., int[]). The format is
        //    implementation‑dependent, but it must contain the elements and be non‑null.
        Integer[] intArray = new Integer[]{1, 2, 3};
        String arrayString = Converter.convertToString(intArray);
        assertNotNull("Array conversion must not be null", arrayString);
        assertThat(arrayString, org.hamcrest.Matchers.allOf(
                org.hamcrest.Matchers.containsString("1"),
                org.hamcrest.Matchers.containsString("2"),
                org.hamcrest.Matchers.containsString("3")
        ));

        // 4. A custom object without a registered converter should fall back to its
        //    toString() method.
        Dummy dummy = new Dummy();
        assertEquals("DummyString", Converter.convertToString(dummy));

        // 5. A collection is also converted to a string representation that includes its elements.
        java.util.List<String> list = java.util.Arrays.asList("a", "b", "c");
        String listString = Converter.convertToString(list);
        assertNotNull("List conversion must not be null", listString);
        assertThat(listString, org.hamcrest.Matchers.allOf(
                org.hamcrest.Matchers.containsString("a"),
                org.hamcrest.Matchers.containsString("b"),
                org.hamcrest.Matchers.containsString("c")
        ));
    }
}
