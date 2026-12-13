package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Timestamp;

public class TimestampConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // Mock a Converter – the TimestampConversions implementation should fall back to its own logic
        // for the supported types, so we simply return null for any conversion request.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class))).thenReturn(null);

        // 1. Input is already a LocalDateTime – should be returned unchanged.
        LocalDateTime original = LocalDateTime.of(2023, 5, 10, 12, 34, 56, 123_456_789);
        LocalDateTime fromLdt = TimestampConversions.toLocalDateTime(original, mockConverter);
        assertSame("LocalDateTime instance should be returned unchanged", original, fromLdt);

        // 2. Input is a java.sql.Timestamp – should be converted to the same LocalDateTime.
        Timestamp sqlTimestamp = Timestamp.valueOf(original);
        LocalDateTime fromSqlTimestamp = TimestampConversions.toLocalDateTime(sqlTimestamp, mockConverter);
        assertEquals("java.sql.Timestamp should convert to equivalent LocalDateTime", original, fromSqlTimestamp);

        // 3. Input is a java.util.Date – should be converted using the system default zone.
        Date utilDate = Date.from(original.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromUtilDate = TimestampConversions.toLocalDateTime(utilDate, mockConverter);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(utilDate.toInstant(), ZoneId.systemDefault());
        assertEquals("java.util.Date should convert to equivalent LocalDateTime in system default zone",
                     expectedFromDate, fromUtilDate);
    }
}
