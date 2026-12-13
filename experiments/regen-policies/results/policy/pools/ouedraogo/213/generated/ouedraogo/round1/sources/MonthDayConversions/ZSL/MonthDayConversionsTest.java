package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.MonthDay;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.MONTH_DAY;
import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /**
     * Helper that creates a minimal {@link Converter} instance.
     * The {@code Converter} is not used by {@code MonthDayConversions.toMap},
     * but the method signature requires it.
     */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_WithValidMonthDay_ReturnsCorrectMap() {
        // Arrange
        MonthDay monthDay = MonthDay.of(12, 25); // Christmas
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the MONTH_DAY key", result.containsKey(MONTH_DAY));
        assertEquals("Value must be MonthDay's ISO string",
                monthDay.toString(),
                result.get(MONTH_DAY));
    }

    @Test
    public void toMap_WithLeapDayMonthDay_ReturnsCorrectString() {
        // Arrange
        MonthDay leapDay = MonthDay.of(2, 29); // February 29th (leap year)
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(leapDay, converter);

        // Assert
        assertEquals("--02-29", result.get(MONTH_DAY));
    }

    @Test
    public void toMap_WithNullConverter_StillWorks() {
        // Arrange
        MonthDay monthDay = MonthDay.of(1, 1);
        Converter nullConverter = null; // Converter is not used inside the method

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, nullConverter);

        // Assert
        assertNotNull(result);
        assertEquals(monthDay.toString(), result.get(MONTH_DAY));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_WithNullMonthDay_ThrowsNPE() {
        // Arrange
        MonthDay nullMonthDay = null;
        Converter converter = createConverter();

        // Act
        MonthDayConversions.toMap(nullMonthDay, converter);
        // Expect NPE because monthDay.toString() is invoked on a null reference
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WithWrongObjectType_ThrowsClassCastException() {
        // Arrange
        String notAMonthDay = "not-a-monthday";
        Converter converter = createConverter();

        // Act
        // The method casts the object to MonthDay, which will fail for a String
        MonthDayConversions.toMap(notAMonthDay, converter);
    }

    @Test
    public void toMap_ReturnsLinkedHashMapPreservingInsertionOrder() {
        // Arrange
        MonthDay monthDay = MonthDay.of(5, 15);
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert
        // The implementation uses LinkedHashMap; we verify that the entry order
        // matches the insertion order (only one entry, but we still check the class type)
        assertTrue("Result map should be an instance of LinkedHashMap",
                result.getClass().getName().contains("LinkedHashMap"));
    }
}
