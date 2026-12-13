package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.Instant;
import java.time.ZoneId;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // ----- Scenario 1: UTC zone, date should match the instant's UTC date -----
        Timestamp utcTimestamp = Timestamp.from(Instant.parse("2023-01-02T15:30:45Z"));

        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        Date resultUtc = TimestampConversions.toSqlDate(utcTimestamp, mockConverter);
        assertEquals(Date.valueOf("2023-01-02"), resultUtc);

        // ----- Scenario 2: America/New_York zone, date should be shifted back one day -----
        Timestamp nyTimestamp = Timestamp.from(Instant.parse("2023-01-02T01:00:00Z"));
        // Change the zone returned by the same mockOptions
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        Date resultNy = TimestampConversions.toSqlDate(nyTimestamp, mockConverter);
        assertEquals(Date.valueOf("2023-01-01"), resultNy);
    }
}
