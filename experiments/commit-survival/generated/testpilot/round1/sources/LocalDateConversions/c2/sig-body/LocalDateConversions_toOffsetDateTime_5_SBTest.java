package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // Arrange: a known LocalDate and a Converter that supplies a known TimeZone
        LocalDate localDate = LocalDate.of(2023, 5, 17);
        TimeZone timeZone = TimeZone.getTimeZone("GMT+02:00");

        // Mock the Converter and its Options hierarchy
        Converter converter = mock(Converter.class);
        Converter.Options options = mock(Converter.Options.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(timeZone);

        // Act: invoke the method under test
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(localDate, converter);

        // Assert: the result should have the same date and the offset derived from the TimeZone
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(timeZone.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(localDate, LocalTime.MIDNIGHT, expectedOffset);

        assertEquals("OffsetDateTime date part should match the input LocalDate", expected.toLocalDate(), result.toLocalDate());
        assertEquals("OffsetDateTime offset should match the TimeZone offset", expected.getOffset(), result.getOffset());
        assertEquals("Full OffsetDateTime should be as expected", expected, result);
    }
}
