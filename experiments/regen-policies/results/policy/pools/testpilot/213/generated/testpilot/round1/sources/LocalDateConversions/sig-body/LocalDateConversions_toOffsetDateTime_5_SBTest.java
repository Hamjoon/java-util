package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toOffsetDateTime_5_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        TimeZone timeZone = TimeZone.getTimeZone("America/New_York");

        Converter converter = mock(Converter.class);
        Options options = mock(Options.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(timeZone);

        // Act
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(localDate, converter);

        // Assert
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(timeZone.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(localDate, LocalTime.MIDNIGHT, expectedOffset);
        assertEquals("OffsetDateTime should match expected value", expected, result);
    }
}
