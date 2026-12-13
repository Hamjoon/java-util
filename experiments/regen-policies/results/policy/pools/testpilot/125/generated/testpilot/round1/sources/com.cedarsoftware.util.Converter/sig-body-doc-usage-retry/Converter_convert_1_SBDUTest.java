package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.EnumSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for the static {@code Converter.convert(Object, Class<T>)} method.
 */
public class Converter_convert_1_SBDUTest {

    // Simple enum used for conversion tests
    private enum Day { MONDAY, TUESDAY, WEDNESDAY }

    @Test
    public void testConvert() throws Exception {
        // 1. String → Long
        Long longResult = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // 2. Double → int (primitive)
        int intResult = Converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        // 3. null → Integer (object) should be null
        Integer nullObj = Converter.convert(null, Integer.class);
        assertNull(nullObj);

        // 4. null → int (primitive) should be default 0
        int nullPrim = Converter.convert(null, int.class);
        assertEquals(0, nullPrim);

        // 5. String → java.util.Date (using a format the converter understands, e.g., "yyyy/MM/dd")
        String dateStr = "2020/01/02";
        Date dateResult = Converter.convert(dateStr, Date.class);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date expectedDate = sdf.parse(dateStr);
        assertEquals(expectedDate, dateResult);

        // 6. String → Enum (requires enum conversion option)
        DefaultConverterOptions enumOptions = new DefaultConverterOptions();
        enumOptions.setEnumConversion(true);
        Day dayResult = Converter.convert("TUESDAY", Day.class, enumOptions);
        assertEquals(Day.TUESDAY, dayResult);

        // 7. Array → List
        String[] array = {"alpha", "beta", "gamma"};
        @SuppressWarnings("unchecked")
        List<String> listResult = (List<String>) Converter.convert(array, List.class);
        assertThat(listResult, Matchers.contains("alpha", "beta", "gamma"));

        // 8. EnumSet conversion from mixed array (enum, string, number)
        Object[] mixed = {Day.MONDAY, "WEDNESDAY", 2}; // 2 -> TUESDAY (ordinal)
        @SuppressWarnings("unchecked")
        EnumSet<Day> enumSet = (EnumSet<Day>) Converter.convert(mixed, EnumSet.class, enumOptions);
        assertTrue(enumSet.contains(Day.MONDAY));
        assertTrue(enumSet.contains(Day.TUESDAY));
        assertTrue(enumSet.contains(Day.WEDNESDAY));
        assertEquals(3, enumSet.size());
    }
}
