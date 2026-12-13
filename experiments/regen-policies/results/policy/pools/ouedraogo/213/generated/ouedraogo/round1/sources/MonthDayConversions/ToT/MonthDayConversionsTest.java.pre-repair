package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.MonthDay;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /** 
     * Typical case – a regular month‑day value is converted to a map 
     * containing the correct key and the string representation "--MM-dd".
     */
    @Test
    public void testToMapTypical() {
        // Arrange
        MonthDay monthDay = MonthDay.of(5, 15); // May 15
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert
        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the MONTH_DAY key",
                result.containsKey(MapConversions.MONTH_DAY));
        assertEquals("Value must be the MonthDay string in '--MM-dd' format",
                "--05-15", result.get(MapConversions.MONTH_DAY));
    }

    /** 
     * Edge case – February 29 (leap‑day) is a valid MonthDay and should be 
     * represented correctly. This also verifies that the method does not 
     * depend on a year component.
     */
    @Test
    public void testToMapLeapDay() {
        // Arrange
        MonthDay leapDay = MonthDay.of(2, 29); // February 29
        Converter converter = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(leapDay, converter);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("--02-29", result.get(MapConversions.MONTH_DAY));
    }

    /** 
     * Error scenario – passing {@code null} as the source object should 
     * result in a NullPointerException because the method attempts to 
     * invoke {@code toString()} on a null reference. The converter argument 
     * is irrelevant for this failure mode.
     */
    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // Act
        MonthDayConversions.toMap(null, converter);

        // No Assert needed – exception is expected
    }
}
