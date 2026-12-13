package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.LocalDate;

public class Converter_convert_2_SBTest {

    @Test
    public void testConvert() {
        // Initialise the Converter with default options (required constructor argument)
        Converter converter = new Converter(new ConverterOptions());

        // 1. Null to primitive int should yield default 0
        int intResult = converter.convert(null, int.class);
        assertEquals(0, intResult);

        // 2. Null to primitive boolean should yield default false
        boolean boolResult = converter.convert(null, boolean.class);
        assertFalse(boolResult);

        // 3. String to Integer conversion
        Integer integerResult = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), integerResult);

        // 4. String to Boolean conversion (case‑insensitive)
        Boolean boolObjResult = converter.convert("true", Boolean.class);
        assertTrue(boolObjResult);

        // 5. Unsupported conversion should throw IllegalArgumentException
        try {
            converter.convert(new Object(), LocalDate.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unsupported conversion"));
        }
    }
}
