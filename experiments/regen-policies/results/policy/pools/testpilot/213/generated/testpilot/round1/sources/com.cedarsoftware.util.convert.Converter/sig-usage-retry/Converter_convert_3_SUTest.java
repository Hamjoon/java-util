package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link Converter#convert(Object, Class)} covering a variety of
 * built‑in conversions as well as a custom conversion added at runtime.
 */
public class Converter_convert_3_SUTest {

    // Simple enum used for the EnumSet conversion test
    private enum Day { MONDAY, TUESDAY, WEDNESDAY }

    // Simple POJO used for the custom conversion test
    private static final class CustomType {
        private final String value;
        CustomType(String value) { this.value = value; }
        @Override public boolean equals(Object o) {
            return (o instanceof CustomType) && value.equals(((CustomType) o).value);
        }
        @Override public int hashCode() { return value.hashCode(); }
        @Override public String toString() { return "CustomType[" + value + "]"; }
    }

    @Test
    public void testConvert() throws Exception {
        // --------------------------------------------------------------------
        // Set up a Converter instance with default options
        // --------------------------------------------------------------------
        Converter converter = new Converter(new DefaultConverterOptions());

        // --------------------------------------------------------------------
        // 1. Simple scalar conversions
        // --------------------------------------------------------------------
        Long longResult = converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        int intResult = converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date expectedDate = sdf.parse("2015/01/01");
        Date dateResult = converter.convert("2015/01/01", Date.class);
        assertEquals(expectedDate, dateResult);

        // --------------------------------------------------------------------
        // 2. Collection / array conversions
        // --------------------------------------------------------------------
        String[] stringArray = {"a", "b", "c"};
        List<String> listResult = converter.convert(stringArray, List.class);
        assertEquals(Arrays.asList("a", "b", "c"), listResult);

        List<Integer> intList = Arrays.asList(1, 2, 3);
        Integer[] intArrayResult = converter.convert(intList, Integer[].class);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArrayResult);

        // --------------------------------------------------------------------
        // 3. EnumSet conversion from heterogeneous array
        // --------------------------------------------------------------------
        Object[] enumInput = {Day.MONDAY, "TUESDAY", 3};
        @SuppressWarnings("unchecked")
        EnumSet<Day> daySet = (EnumSet<Day>) (Object) converter.convert(enumInput, Day.class);
        assertNotNull(daySet);
        assertEquals(3, daySet.size());
        assertTrue(daySet.contains(Day.MONDAY));
        assertTrue(daySet.contains(Day.TUESDAY));
        assertTrue(daySet.contains(Day.WEDNESDAY));

        // --------------------------------------------------------------------
        // 4. Custom conversion added at runtime
        // --------------------------------------------------------------------
        // The lambda must explicitly declare the source type (String) so that
        // the generic signature of addConversion matches correctly.
        converter.addConversion(String.class, CustomType.class,
                (String from, Converter conv) -> new CustomType(from));

        CustomType customResult = converter.convert("value", CustomType.class);
        assertEquals(new CustomType("value"), customResult);
    }
}
