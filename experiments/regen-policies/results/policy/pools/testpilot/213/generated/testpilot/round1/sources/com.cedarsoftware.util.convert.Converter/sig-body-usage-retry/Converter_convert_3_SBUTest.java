package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;
import java.util.EnumSet;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering a variety of
 * conversion scenarios in a single test method.
 */
public class Converter_convert_3_SBUTest {

    /** Simple enum used for enum‑set conversion tests. */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /** Simple custom type used for user‑added conversion tests. */
    private static class CustomType {
        private final String value;
        CustomType(String value) { this.value = value; }
        String getValue() { return value; }
    }

    @Test
    public void testConvert() {
        // -----------------------------------------------------------------
        // 1. Basic built‑in conversions
        // -----------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());

        // String → Long
        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // null → primitive int (should yield default 0)
        int intResult = converter.convert(null, int.class);
        assertEquals(0, intResult);

        // List<Integer> → Integer[]
        List<Integer> numbers = Arrays.asList(1, 2, 3);
        Integer[] arrayResult = converter.convert(numbers, Integer[].class);
        assertArrayEquals(new Integer[]{1, 2, 3}, arrayResult);

        // -----------------------------------------------------------------
        // 2. User‑added conversion
        // -----------------------------------------------------------------
        converter.addConversion(String.class, CustomType.class,
                (from, conv) -> new CustomType((String) from));

        CustomType customResult = converter.convert("custom-value", CustomType.class);
        assertNotNull(customResult);
        assertEquals("custom-value", customResult.getValue());

        // -----------------------------------------------------------------
        // 3. Collection → EnumSet conversion (library‑provided)
        // -----------------------------------------------------------------
        // The integer 2 corresponds to Day.WEDNESDAY (ordinal 2).
        Object[] enumInput = { Day.MONDAY, "TUESDAY", 2 };
        @SuppressWarnings("unchecked")
        EnumSet<Day> enumSet = (EnumSet<Day>) (Object) converter.convert(enumInput, Day.class);
        assertNotNull(enumSet);
        assertEquals(3, enumSet.size());
        assertTrue(enumSet.containsAll(Arrays.asList(Day.MONDAY, Day.TUESDAY, Day.WEDNESDAY)));
    }
}
