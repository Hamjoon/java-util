package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toOffsetDateTime(Object, Converter)}.
 */
public class InstantConversions_toOffsetDateTime_3_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // Mock the ConverterOptions to avoid NPE inside InstantConversions
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Return UTC as the default time‑zone (any non‑null value works for the test)
        Mockito.when(mockOptions.getTimeZone()).thenReturn(ZoneOffset.UTC);

        Instant instant = Instant.parse("2023-01-02T03:04:05.006Z");
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);

        // Act & Assert

        // 1. From an Instant
        OffsetDateTime fromInstant = InstantConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals("Conversion from Instant failed", expected, fromInstant);

        // 2. From a java.util.Date
        Date date = Date.from(instant);
        OffsetDateTime fromDate = InstantConversions.toOffsetDateTime(date, mockConverter);
        assertEquals("Conversion from Date failed", expected, fromDate);

        // 3. From a Long representing epoch milliseconds
        Long epochMillis = instant.toEpochMilli();
        OffsetDateTime fromLong = InstantConversions.toOffsetDateTime(epochMillis, mockConverter);
        assertEquals("Conversion from Long epoch millis failed", expected, fromLong);

        // 4. From an ISO‑8601 String
        String isoString = "2023-01-02T03:04:05.006Z";
        OffsetDateTime fromString = InstantConversions.toOffsetDateTime(isoString, mockConverter);
        assertEquals("Conversion from ISO‑8601 String failed", expected, fromString);

        // 5. From null should return null
        assertNull("Conversion from null should return null",
                InstantConversions.toOffsetDateTime(null, mockConverter));
    }
}
