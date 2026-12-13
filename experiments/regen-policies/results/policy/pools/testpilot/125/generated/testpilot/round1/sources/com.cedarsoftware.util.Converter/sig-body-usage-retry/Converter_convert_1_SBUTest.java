package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Tests for the static {@link Converter#convert(Object, Class)} method.
 */
public class Converter_convert_1_SBUTest {

    @Test
    public void testConvert() throws Exception {
        // Simple numeric conversion: String -> Long
        Long longResult = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // Simple numeric conversion: Double -> int (primitive)
        int intResult = Converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        // Date conversion: String -> Date (using default date format "yyyy/MM/dd")
        String dateStr = "2015/01/01";
        Date dateResult = Converter.convert(dateStr, Date.class);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date expectedDate = sdf.parse(dateStr);
        // Dates may lose milliseconds precision depending on the converter; compare time values.
        assertEquals(expectedDate.getTime(), dateResult.getTime());

        // Reverse conversion: Date -> String (should use the same default format)
        String backToString = Converter.convert(dateResult, String.class);
        assertEquals(dateStr, backToString);

        // Null handling: converting null should return null for reference types
        String nullResult = Converter.convert(null, String.class);
        assertNull(nullResult);

        // Custom conversion registration and usage
        // Register a simple custom converter that turns a String into a custom wrapper type.
        class Wrapper {
            final String value;
            Wrapper(String v) { this.value = v; }
            @Override public boolean equals(Object o) {
                return (o instanceof Wrapper) && ((Wrapper) o).value.equals(this.value);
            }
        }

        // The Converter class has a no‑arg constructor; use it to create an instance.
        Converter customConverter = new Converter();

        // Register the custom conversion (String -> Wrapper)
        customConverter.addConversion(String.class, Wrapper.class,
                (from, conv) -> new Wrapper((String) from));

        // Use the instance‑based converter for the custom type
        Wrapper wrapper = customConverter.convert("custom", Wrapper.class);
        assertEquals(new Wrapper("custom"), wrapper);
    }
}
