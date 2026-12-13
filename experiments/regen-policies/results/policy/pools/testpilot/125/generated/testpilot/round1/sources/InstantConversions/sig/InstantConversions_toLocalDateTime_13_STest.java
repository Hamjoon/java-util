package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

public class InstantConversions_toLocalDateTime_13_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        LocalDateTime expectedFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

        // Act & Assert for Instant input
        LocalDateTime resultFromInstant = InstantConversions.toLocalDateTime(instant, mockConverter);
        assertEquals("Instant should be converted to correct LocalDateTime", expectedFromInstant, resultFromInstant);

        // Act & Assert for java.util.Date input
        Date date = Date.from(instant);
        LocalDateTime resultFromDate = InstantConversions.toLocalDateTime(date, mockConverter);
        assertEquals("Date should be converted to correct LocalDateTime", expectedFromInstant, resultFromDate);

        // Act & Assert for LocalDateTime input (should be returned unchanged)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime resultFromLdt = InstantConversions.toLocalDateTime(now, mockConverter);
        assertSame("LocalDateTime input should be returned unchanged", now, resultFromLdt);

        // Act & Assert for null input (should return null)
        LocalDateTime resultFromNull = InstantConversions.toLocalDateTime(null, mockConverter);
        assertNull("Null input should return null", resultFromNull);
    }
}
