package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1. Null input should return null.
        //    The original implementation may try to use the supplied
        //    Converter even when the source is null, so we provide a mock
        //    Converter that simply returns null for any conversion.
        // -----------------------------------------------------------------
        Converter nullSafeConverter = mock(Converter.class);
        when(nullSafeConverter.convert(any(), eq(LocalDateTime.class))).thenReturn(null);
        assertNull(TimestampConversions.toLocalDateTime(null, nullSafeConverter));

        // -----------------------------------------------------------------
        // 2. When the source is already a LocalDateTime it should be returned unchanged.
        // -----------------------------------------------------------------
        LocalDateTime now = LocalDateTime.now();
        assertSame(now, TimestampConversions.toLocalDateTime(now, nullSafeConverter));

        // -----------------------------------------------------------------
        // 3. java.util.Date conversion – should be converted using the system default zone.
        // -----------------------------------------------------------------
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(epoch.toInstant(), ZoneId.systemDefault());
        LocalDateTime resultFromDate = TimestampConversions.toLocalDateTime(epoch, nullSafeConverter);
        assertEquals(expectedFromDate, resultFromDate);

        // -----------------------------------------------------------------
        // 4. String conversion – the method should delegate to the supplied Converter.
        // -----------------------------------------------------------------
        String isoString = "2023-01-02T03:04:05";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 1, 2, 3, 4, 5);

        // Re‑configure the same mock to return the expected value for the specific string.
        when(nullSafeConverter.convert(eq(isoString), eq(LocalDateTime.class))).thenReturn(expectedFromString);

        LocalDateTime resultFromString = TimestampConversions.toLocalDateTime(isoString, nullSafeConverter);
        assertEquals(expectedFromString, resultFromString);

        // Verify that the converter was called exactly once with the correct arguments.
        verify(nullSafeConverter, times(1)).convert(eq(isoString), eq(LocalDateTime.class));
    }
}
