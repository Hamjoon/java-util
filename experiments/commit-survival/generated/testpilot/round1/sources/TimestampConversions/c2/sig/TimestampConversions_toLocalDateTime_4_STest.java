package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.mockito.Mockito.*;

public class TimestampConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // 1. Null input should return null (no conversion needed)
        assertNull(TimestampConversions.toLocalDateTime(null, null));

        // 2. When the source is already a LocalDateTime it should be returned unchanged
        LocalDateTime now = LocalDateTime.now();
        assertSame(now, TimestampConversions.toLocalDateTime(now, null));

        // 3. java.util.Date conversion – should be converted using the system default zone
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(epoch.toInstant(), ZoneId.systemDefault());
        LocalDateTime resultFromDate = TimestampConversions.toLocalDateTime(epoch, null);
        assertEquals(expectedFromDate, resultFromDate);

        // 4. String conversion – the method should delegate to the supplied Converter
        String isoString = "2023-01-02T03:04:05";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(isoString), eq(LocalDateTime.class))).thenReturn(expectedFromString);

        LocalDateTime resultFromString = TimestampConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals(expectedFromString, resultFromString);
        // verify that the converter was actually called once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(isoString), eq(LocalDateTime.class));
    }
}
