package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // 1️⃣ Long input – the Calendar should contain the exact millisecond value.
        Long millis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Calendar calFromLong = NumberConversions.toCalendar(millis, null);
        assertNotNull("Calendar must not be null for Long input", calFromLong);
        assertEquals("Calendar time must equal the supplied long value",
                millis.longValue(), calFromLong.getTimeInMillis());

        // 2️⃣ String that represents a number – conversion should yield the same instant.
        String numericString = "1609459200000";
        Calendar calFromString = NumberConversions.toCalendar(numericString, null);
        assertNotNull("Calendar must not be null for numeric String input", calFromString);
        assertEquals("String numeric conversion should produce identical millis",
                Long.parseLong(numericString), calFromString.getTimeInMillis());

        // 3️⃣ Integer input – should be promoted to long without loss.
        Integer intVal = 123456789;
        Calendar calFromInt = NumberConversions.toCalendar(intVal, null);
        assertNotNull("Calendar must not be null for Integer input", calFromInt);
        assertEquals("Integer conversion should be treated as long",
                intVal.longValue(), calFromInt.getTimeInMillis());
    }
}
