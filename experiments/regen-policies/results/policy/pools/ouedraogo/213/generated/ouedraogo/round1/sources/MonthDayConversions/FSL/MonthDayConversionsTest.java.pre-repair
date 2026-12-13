package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.MonthDay;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /** Helper to create a dummy Converter instance – the method under test does not use it. */
    private static Converter dummyConverter() {
        // Converter has a public constructor that takes ConverterOptions.
        // Use a default‑constructed ConverterOptions (assuming it has a public no‑arg ctor).
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_ReturnsLinkedHashMap_WithCorrectKeyAndValue() {
        MonthDay md = MonthDay.of(12, 25); // "--12-25"
        Map<String, Object> result = MonthDayConversions.toMap(md, dummyConverter());

        // Verify the map implementation
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);

        // Verify exactly one entry
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify key
        assertTrue("Map should contain the MONTH_DAY key",
                result.containsKey(MapConversions.MONTH_DAY));

        // Verify value format
        assertEquals("Value should be MonthDay.toString()", md.toString(),
                result.get(MapConversions.MONTH_DAY));
    }

    @Test
    public void toMap_HandlesSingleDigitMonthAndDay_WithLeadingZeros() {
        MonthDay md = MonthDay.of(2, 5); // "--02-05"
        Map<String, Object> result = MonthDayConversions.toMap(md, dummyConverter());

        assertEquals("--02-05", result.get(MapConversions.MONTH_DAY));
    }

    @Test
    public void toMap_HandlesLeapDay() {
        MonthDay md = MonthDay.of(2, 29); // "--02-29"
        Map<String, Object> result = MonthDayConversions.toMap(md, dummyConverter());

        assertEquals("--02-29", result.get(MapConversions.MONTH_DAY));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_NullMonthDay_ThrowsNullPointerException() {
        // The method casts the argument and then calls toString(); a null argument triggers NPE.
        MonthDayConversions.toMap(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_NonMonthDayArgument_ThrowsClassCastException() {
        // Passing a String (or any non‑MonthDay) should cause a ClassCastException on the cast.
        MonthDayConversions.toMap("not a MonthDay", dummyConverter());
    }

    @Test
    public void toMap_IgnoresConverterParameter() {
        MonthDay md = MonthDay.of(7, 4);
        // Pass a null converter – the method should still work because it never uses the parameter.
        Map<String, Object> result = MonthDayConversions.toMap(md, null);
        assertEquals(md.toString(), result.get(MapConversions.MONTH_DAY));
    }
}
