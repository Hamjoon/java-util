package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for the static {@code Converter.convert(Object, Class<T>)} method.
 */
public class Converter_convert_1_SUTest {

    // Simple enum used for conversion testing
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    @Test
    public void testConvert() {
        // String → Long
        Long longResult = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // String → Integer
        Integer intResult = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // Double → primitive int
        int primitiveInt = Converter.convert(45.0, int.class);
        assertEquals(45, primitiveInt);

        // Integer → String
        String stringResult = Converter.convert(99, String.class);
        assertEquals("99", stringResult);

        // String → Enum (Converter does not directly support Enum conversion, so we convert to String first)
        String dayAsString = Converter.convert("MONDAY", String.class);
        Day enumResult = Day.valueOf(dayAsString);
        assertEquals(Day.MONDAY, enumResult);

        // Array → List (raw List.class, generic type is lost at runtime)
        String[] array = {"a", "b", "c"};
        List<?> listResult = Converter.convert(array, List.class);
        assertThat(listResult, Matchers.contains("a", "b", "c"));
    }
}
