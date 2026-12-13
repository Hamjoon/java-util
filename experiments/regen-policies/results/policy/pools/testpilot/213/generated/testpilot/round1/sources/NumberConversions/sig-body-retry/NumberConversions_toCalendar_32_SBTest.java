package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

/**
 * Fixed test for {@link NumberConversions#toCalendar(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument,
 * which caused a {@link NullPointerException} inside the conversion logic.
 * This version creates a real {@code Converter} instance and re‑uses it for
 * all conversion calls.
 */
public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // a single Converter instance used for all conversions
        Converter converter = new Converter();

        // 1️⃣ Long input – the Calendar should contain the exact millisecond value.
        Long millis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Calendar calFromLong = NumberConversions.toCalendar(millis, converter);
        assertNotNull("Calendar must not be null for Long input", calFromLong);
        assertEquals("Calendar time must equal the supplied long value",
                millis.longValue(), calFromLong.getTimeInMillis());

        // 2️⃣ String that represents a number – conversion should yield the same instant.
        String numericString = "1609459200000";
        Calendar calFromString = NumberConversions.toCalendar(numericString, converter);
        assertNotNull("Calendar must not be null for numeric String input", calFromString);
        assertEquals("String numeric conversion should produce identical millis",
                Long.parseLong(numericString), calFromString.getTimeInMillis());

        // 3️⃣ Integer input – should be promoted to long without loss.
        Integer intVal = 123456789;
        Calendar calFromInt = NumberConversions.toCalendar(intVal, converter);
        assertNotNull("Calendar must not be null for Integer input", calFromInt);
        assertEquals("Integer conversion should be treated as long",
                intVal.longValue(), calFromInt.getTimeInMillis());
    }
}
