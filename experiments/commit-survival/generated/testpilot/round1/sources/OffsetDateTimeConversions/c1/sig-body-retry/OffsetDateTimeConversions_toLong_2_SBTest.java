package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a known OffsetDateTime in UTC
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.UTC);
        long expectedEpochMilli = odt.toInstant().toEpochMilli();

        // A mock Converter – the conversion logic inside OffsetDateTimeConversions does not rely on it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – direct OffsetDateTime instance
        long resultFromOffsetDateTime = OffsetDateTimeConversions.toLong(odt, mockConverter);

        // Act – ISO‑8601 string representation of the same instant (parse to OffsetDateTime first)
        long resultFromString = OffsetDateTimeConversions.toLong(OffsetDateTime.parse(odt.toString()), mockConverter);

        // Act – java.time.Instant instance (should also be accepted)
        long resultFromInstant = OffsetDateTimeConversions.toLong(Instant.ofEpochMilli(expectedEpochMilli), mockConverter);

        // Act – java.util.Date instance (legacy API)
        long resultFromDate = OffsetDateTimeConversions.toLong(java.util.Date.from(odt.toInstant()), mockConverter);

        // Act – a numeric Long (already epoch milli)
        long resultFromLong = OffsetDateTimeConversions.toLong(Long.valueOf(expectedEpochMilli), mockConverter);

        // Assert – all conversions yield the same epoch milli value
        assertEquals("OffsetDateTime conversion failed", expectedEpochMilli, resultFromOffsetDateTime);
        assertEquals("String conversion failed", expectedEpochMilli, resultFromString);
        assertEquals("Instant conversion failed", expectedEpochMilli, resultFromInstant);
        assertEquals("Date conversion failed", expectedEpochMilli, resultFromDate);
        assertEquals("Long conversion failed", expectedEpochMilli, resultFromLong);
    }
}
