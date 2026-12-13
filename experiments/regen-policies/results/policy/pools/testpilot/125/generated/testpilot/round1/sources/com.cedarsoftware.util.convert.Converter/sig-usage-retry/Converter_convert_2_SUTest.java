package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.text.SimpleDateFormat;

public class Converter_convert_2_SUTest {

    @Test
    public void testConvert() throws Exception {
        // Create a Converter instance with default options
        Converter converter = new Converter(new DefaultConverterOptions());

        // ----- Simple built‑in conversions -----
        // String → Long
        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // Double → int (primitive)
        int intResult = converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        // String → java.util.Date (default pattern yyyy/MM/dd)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date expectedDate = sdf.parse("2015/01/01");
        Date actualDate = converter.convert("2015/01/01", Date.class);
        assertEquals(expectedDate, actualDate);

        // ----- Custom conversion -----
        // Define a simple custom type
        class CustomType {
            final String value;
            CustomType(String v) { this.value = v; }
            @Override public boolean equals(Object o) {
                return o instanceof CustomType && ((CustomType) o).value.equals(value);
            }
            @Override public int hashCode() { return value.hashCode(); }
        }

        // Register a custom conversion from String to CustomType
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        // Verify the custom conversion works
        CustomType customResult = converter.convert("hello", CustomType.class);
        assertEquals(new CustomType("hello"), customResult);
    }
}
