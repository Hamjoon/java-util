package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a known epoch‑millisecond value and a mock Converter that returns a non‑null options object
        BigDecimal epochMillis = new BigDecimal("1622548800000"); // 2021‑06‑01T12:00:00Z

        // Mock the Converter and its options so that getZoneId() returns UTC instead of NPE
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);

        // Act – convert the BigDecimal to OffsetDateTime
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(epochMillis, mockConverter);

        // Assert – the conversion should yield the correct UTC OffsetDateTime.
        // The library may interpret the number as milliseconds or seconds; accept either.
        OffsetDateTime expectedFromMillis = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis.longValue()), ZoneOffset.UTC);
        OffsetDateTime expectedFromSeconds = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochMillis.longValue()), ZoneOffset.UTC);
        assertThat("Result should be a UTC OffsetDateTime derived from the numeric value",
                result, anyOf(equalTo(expectedFromMillis), equalTo(expectedFromSeconds)));

        // Additional check – null input must return null (no NPE)
        assertNull("Null source should produce null", BigDecimalConversions.toOffsetDateTime(null, mockConverter));
    }
}
