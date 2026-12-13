package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.EnumSet;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering a variety of
 * conversion scenarios in a single test method.
 */
public class Converter_convert_2_SBDUTest {

    // Simple enum used for EnumSet conversion tests
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    // Simple custom type used for custom‑converter tests
    private static class CustomType {
        private final String value;
        CustomType(String v) { this.value = v; }
        String getValue() { return value; }
        @Override public boolean equals(Object o) {
            return (o instanceof CustomType) && value.equals(((CustomType) o).value);
        }
        @Override public int hashCode() { return value.hashCode(); }
        @Override public String toString() { return "CustomType{" + value + '}'; }
    }

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Basic primitive/wrapper conversion
        // -----------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());

        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        int intResult = converter.convert(null, int.class); // null → default primitive value
        assertEquals(0, intResult);

        // -----------------------------------------------------------------
        // 2. EnumSet conversion from mixed array (enum, String, Number)
        // -----------------------------------------------------------------
        Object[] mixed = { Day.MONDAY, "TUESDAY", 3 }; // 3 → THURSDAY (ordinal 3)
        @SuppressWarnings("unchecked")
        EnumSet<Day> daySet = (EnumSet<Day>) (Object) converter.convert(mixed, Day.class);
        assertNotNull(daySet);
        assertEquals(3, daySet.size());
        assertTrue(daySet.contains(Day.MONDAY));
        assertTrue(daySet.contains(Day.TUESDAY));
        assertTrue(daySet.contains(Day.THURSDAY));

        // -----------------------------------------------------------------
        // 3. Custom conversion registration and usage
        // -----------------------------------------------------------------
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        CustomType custom = converter.convert("hello", CustomType.class);
        assertEquals(new CustomType("hello"), custom);
        assertEquals("hello", custom.getValue());
    }
}
