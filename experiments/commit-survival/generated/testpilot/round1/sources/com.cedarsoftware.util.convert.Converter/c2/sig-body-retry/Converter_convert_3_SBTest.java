package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.LocalDate;

public class Converter_convert_3_SBTest {

    @Test
    public void testConvert() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Simple supported conversion: String -> Integer
        Integer intFromString = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intFromString);

        // Primitive target type: Integer -> int (should be auto‑boxed)
        int intFromInteger = converter.convert(456, int.class);
        assertEquals(456, intFromInteger);

        // Null toType should raise IllegalArgumentException
        try {
            converter.convert("any", null);
            fail("Expected IllegalArgumentException when toType is null");
        } catch (IllegalArgumentException e) {
            // The exact message may vary between library versions; we only verify that an
            // IllegalArgumentException is thrown.
        }

        // Unsupported conversion should raise IllegalArgumentException containing the word "Unsupported"
        try {
            converter.convert(new Object(), LocalDate.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unsupported"));
        }
    }
}
