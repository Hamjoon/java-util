package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.YearMonth;
import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;
import static com.cedarsoftware.util.convert.MapConversions.YEAR_MONTH;

public class YearMonthConversionsTest {

    /**
     * Verify that a valid {@link YearMonth} is converted into a {@link Map}
     * containing a single entry whose key is {@link MapConversions#YEAR_MONTH}
     * and whose value is the result of {@link YearMonth#toString()}.
     */
    @Test
    public void testToMapWithValidYearMonth() {
        // Arrange
        YearMonth ym = YearMonth.of(2023, 5); // yields "2023-05"
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map result = YearMonthConversions.toMap(ym, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses a LinkedHashMap – verify the concrete type
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        // Exactly one entry is expected
        assertEquals("Map should contain exactly one entry", 1, result.size());
        // The key must be the constant YEAR_MONTH
        assertTrue("Map must contain the YEAR_MONTH key", result.containsKey(YEAR_MONTH));
        // The value must be the ISO‑8601 representation of the YearMonth
        assertEquals("Value must match YearMonth.toString()", ym.toString(), result.get(YEAR_MONTH));
    }

    /**
     * The method does not use the {@code Converter} argument, therefore passing
     * {@code null} should still succeed as long as the {@code from} argument is
     * non‑null.
     */
    @Test
    public void testToMapWithNullConverter() {
        // Arrange
        YearMonth ym = YearMonth.of(1999, 12);

        // Act
        Map result = YearMonthConversions.toMap(ym, null);

        // Assert
        assertNotNull(result);
        assertEquals(ym.toString(), result.get(YEAR_MONTH));
    }

    /**
     * Passing a {@code null} {@code from} argument causes a {@code NullPointerException}
     * because the implementation casts to {@link YearMonth} and then dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapWithNullFromThrowsNPE() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        YearMonthConversions.toMap(null, converter);

        // Exception expected – no further assertions
    }

    /**
     * Ensure that the map returned by {@code toMap} is independent of subsequent
     * modifications to the original {@link YearMonth} (which is immutable) and that
     * modifications to the returned map do not affect future calls.
     */
    @Test
    public void testReturnedMapIsIndependent() {
        // Arrange
        YearMonth ym = YearMonth.of(2020, 1);
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> firstMap = YearMonthConversions.toMap(ym, converter);
        firstMap.put("extra", "value"); // mutate the map

        Map<String, Object> secondMap = YearMonthConversions.toMap(ym, converter);

        // Assert
        assertTrue(firstMap.containsKey("extra"));
        assertFalse("Second call must return a fresh map without the extra entry",
                secondMap.containsKey("extra"));
        assertEquals(ym.toString(), secondMap.get(YEAR_MONTH));
    }

    /**
     * Verify that the string representation used in the map matches the exact
     * format produced by {@link YearMonth#toString()}, including the leading zero
     * for months 1‑9.
     */
    @Test
    public void testToMapMonthFormatting() {
        // Arrange
        YearMonth ym = YearMonth.of(2021, 3); // March should be "2021-03"
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> map = YearMonthConversions.toMap(ym, converter);

        // Assert
        assertEquals("2021-03", map.get(YEAR_MONTH));
    }
}
