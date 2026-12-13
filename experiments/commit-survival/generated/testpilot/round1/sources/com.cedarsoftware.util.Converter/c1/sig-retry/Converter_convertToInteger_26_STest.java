package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converter_convertToInteger_26_STest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertThat(Converter.convertToInteger(null), is(nullValue()));

        // Direct Integer should be returned unchanged
        Integer intVal = 123;
        assertThat(Converter.convertToInteger(intVal), is(intVal));

        // Long values should be converted (truncated if necessary)
        Long longVal = 456L;
        assertThat(Converter.convertToInteger(longVal), is(456));

        // String containing a valid integer should be parsed
        assertThat(Converter.convertToInteger("789"), is(789));

        // String containing a non‑numeric value should throw IllegalArgumentException
        try {
            Converter.convertToInteger("notANumber");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Boolean true should be converted to 1, false to 0
        assertThat(Converter.convertToInteger(Boolean.TRUE), is(1));
        assertThat(Converter.convertToInteger(Boolean.FALSE), is(0));

        // An object that cannot be converted should return null
        Object dummy = new Object();
        assertThat(Converter.convertToInteger(dummy), is(nullValue()));
    }
}
