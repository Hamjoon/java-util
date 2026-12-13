package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;

public class LocalDateTimeConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // ----- LocalDateTime conversion -----
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000); // 123 ms
        Timestamp expectedFromLdt = Timestamp.valueOf(ldt);
        Timestamp actualFromLdt = LocalDateTimeConversions.toTimestamp(ldt, Mockito.mock(Converter.class));
        assertEquals("Timestamp from LocalDateTime should match Timestamp.valueOf()", expectedFromLdt, actualFromLdt);

        // ----- java.util.Date conversion -----
        long epochMillis = 1684320896123L; // arbitrary epoch milliseconds
        Date date = new Date(epochMillis);
        Timestamp expectedFromDate = new Timestamp(epochMillis);
        Timestamp actualFromDate = LocalDateTimeConversions.toTimestamp(date, Mockito.mock(Converter.class));
        assertEquals("Timestamp from java.util.Date should reflect the same epoch milliseconds", expectedFromDate, actualFromDate);

        // ----- Null handling -----
        Timestamp nullResult = LocalDateTimeConversions.toTimestamp(null, Mockito.mock(Converter.class));
        assertNull("Converting null should return null", nullResult);
    }
}
