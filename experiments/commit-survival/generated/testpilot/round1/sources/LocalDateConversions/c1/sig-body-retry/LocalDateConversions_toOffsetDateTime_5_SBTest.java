package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Tests the {@code LocalDateConversions.toOffsetDateTime(Object, Converter)} method.
 */
public class LocalDateConversions_toOffsetDateTime_5_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a LocalDate instance to convert
        LocalDate localDate = LocalDate.of(2023, 5, 15);

        // Mock the Converter hierarchy to supply a specific TimeZone
        Converter mockConverter = Mockito.mock(Converter.class);
        TimeZone timeZone = TimeZone.getTimeZone("America/Los_Angeles"); // a non‑UTC zone

        // Use a simple concrete Options implementation (defined below) instead of a mock
        Options testOptions = new Options(timeZone);
        Mockito.when(mockConverter.getOptions()).thenReturn(testOptions);

        // Compute the expected OffsetDateTime manually
        long currentMillis = System.currentTimeMillis();
        int offsetSeconds = timeZone.getOffset(currentMillis) / 1000;
        ZoneOffset zoneOffset = ZoneOffset.ofTotalSeconds(offsetSeconds);
        OffsetDateTime expected = OffsetDateTime.of(localDate, LocalTime.MIDNIGHT, zoneOffset);

        // Act: invoke the method under test
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(localDate, mockConverter);

        // Assert: the result matches the expected value
        assertEquals("OffsetDateTime conversion did not produce the expected result", expected, actual);
    }
}

/**
 * Minimal stub of the {@code Options} class required for the test.
 * It only provides the {@code getTimeZone()} method used by the conversion logic.
 */
class Options {
    private final TimeZone timeZone;

    Options(TimeZone timeZone) {
        this.timeZone = timeZone;
    }

    public TimeZone getTimeZone() {
        return timeZone;
    }
}
