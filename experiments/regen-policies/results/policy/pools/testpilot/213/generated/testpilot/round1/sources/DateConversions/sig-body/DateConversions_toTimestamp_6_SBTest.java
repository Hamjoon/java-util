package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;

public class DateConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // ------------------------------------------------------------
        // 1) Verify that a String is converted to a Timestamp via the
        //    supplied Converter (mocked to return a known long value).
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("12345", Long.class)).thenReturn(12345L);

        Timestamp tsFromString = DateConversions.toTimestamp("12345", mockConverter);
        assertNotNull("Timestamp from String should not be null", tsFromString);
        assertEquals("Timestamp value should match the long supplied by the mock",
                     12345L, tsFromString.getTime());

        // ------------------------------------------------------------
        // 2) Verify that a java.util.Date is converted correctly.
        //    The method should produce a Timestamp with the same epoch
        //    millisecond value as the original Date.
        // ------------------------------------------------------------
        Date date = new Date(1609459200000L); // 2021‑01‑01 00:00:00 UTC
        Timestamp tsFromDate = DateConversions.toTimestamp(date, mockConverter);
        assertNotNull("Timestamp from java.util.Date should not be null", tsFromDate);
        assertEquals("Timestamp should preserve the Date's epoch milliseconds",
                     date.getTime(), tsFromDate.getTime());

        // ------------------------------------------------------------
        // 3) Verify that a java.sql.Timestamp is handled correctly.
        //    The returned Timestamp should have the same instant as the
        //    input Timestamp (including nanoseconds).
        // ------------------------------------------------------------
        Timestamp original = new Timestamp(1622505600123L); // 2021‑06‑01 00:00:00.123
        Timestamp tsFromTimestamp = DateConversions.toTimestamp(original, mockConverter);
        assertNotNull("Timestamp from java.sql.Timestamp should not be null", tsFromTimestamp);
        assertEquals("Timestamp should preserve the original instant (milliseconds)",
                     original.getTime(), tsFromTimestamp.getTime());
        assertEquals("Timestamp should preserve the original nanoseconds",
                     original.getNanos(), tsFromTimestamp.getNanos());
    }
}
