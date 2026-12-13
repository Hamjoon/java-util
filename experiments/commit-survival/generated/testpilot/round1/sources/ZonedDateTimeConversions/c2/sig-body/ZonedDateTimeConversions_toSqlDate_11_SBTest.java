package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.sql.Date;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toSqlDate_11_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known instant
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 2, 15, 30, 45, 0, ZoneOffset.UTC);
        long expectedEpochMillis = zdt.toInstant().toEpochMilli();

        // Mock a Converter that will return the epoch millis when asked for a Long
        @SuppressWarnings("unchecked")
        Converter converter = mock(Converter.class);
        when(converter.convert(any(), eq(Long.class))).thenReturn(expectedEpochMillis);

        // Act – convert a ZonedDateTime
        Date sqlDateFromZdt = ZonedDateTimeConversions.toSqlDate(zdt, converter);

        // Assert – the resulting java.sql.Date holds the same millisecond value
        assertNotNull(sqlDateFromZdt);
        assertEquals("SQL Date from ZonedDateTime should match epoch millis", expectedEpochMillis, sqlDateFromZdt.getTime());

        // Act – convert a Long directly
        Date sqlDateFromLong = ZonedDateTimeConversions.toSqlDate(Long.valueOf(expectedEpochMillis), converter);

        // Assert – the resulting java.sql.Date also matches the epoch millis
        assertNotNull(sqlDateFromLong);
        assertEquals("SQL Date from Long should match epoch millis", expectedEpochMillis, sqlDateFromLong.getTime());
    }
}
