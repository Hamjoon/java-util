package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toDate_5_SBTest {

    @Test
    public void testToDate() {
        // epoch milliseconds for 2021‑06‑01T00:00:00Z
        long epoch = 1622548800000L;

        // 1. Convert from a Long
        Date fromLong = DateConversions.toDate(epoch, (Converter) null);
        assertNotNull("Resulting Date should not be null", fromLong);
        assertEquals("Date from Long should have the same epoch", epoch, fromLong.getTime());

        // 2. Convert from a String that represents a long value
        Date fromString = DateConversions.toDate(String.valueOf(epoch), (Converter) null);
        assertNotNull("Resulting Date should not be null", fromString);
        assertEquals("Date from String should have the same epoch", epoch, fromString.getTime());

        // 3. Convert from an existing Date instance
        Date original = new Date(epoch);
        Date fromDate = DateConversions.toDate(original, (Converter) null);
        assertNotNull("Resulting Date should not be null", fromDate);
        assertEquals("Date from Date should have the same epoch", epoch, fromDate.getTime());
        // The method should create a new Date instance, not return the original
        assertNotSame("A new Date instance should be created", original, fromDate);
    }
}
