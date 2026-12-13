package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for the static {@code Converter.convert(Object, Class<T>)} method.
 */
public class Converter_convert_1_SUTest {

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

        // 3. String → Date (using default date format "yyyy/MM/dd")
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date expectedDate = sdf.parse("2015/01/01");
        Date dateResult = Converter.convert("2015/01/01", Date.class);
        assertEquals(expectedDate, dateResult);

        // 4. String → Enum (requires enum conversion option)
        DefaultConverterOptions enumOptions = new DefaultConverterOptions();
        enumOptions.setEnumConversion(true);               // enable enum conversion
        Day dayResult = Converter.convert("MONDAY", Day.class, enumOptions);
        assertEquals(Day.MONDAY, dayResult);

        // 5. Array → List
        String[] stringArray = {"a", "b", "c"};
        @SuppressWarnings("unchecked")
        List<String> listResult = (List<String>) Converter.convert(stringArray, List.class);
        assertThat(listResult, Matchers.contains("a", "b", "c"));

        // 6. List → Array
        List<Integer> integerList = Arrays.asList(1, 2, 3);
        Integer[] arrayResult = Converter.convert(integerList, Integer[].class);
        assertArrayEquals(new Integer[]{1, 2, 3}, arrayResult);
    }
}
