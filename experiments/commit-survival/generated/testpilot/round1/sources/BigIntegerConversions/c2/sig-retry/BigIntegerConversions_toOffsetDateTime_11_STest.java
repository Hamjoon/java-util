package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigIntegerConversions_toOffsetDateTime_11_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known epoch‑second value and the corresponding OffsetDateTime (UTC)
        long epochSeconds = 1_609_459_200L; // 2021‑01‑01T00:00:00Z
        BigInteger bigInt = BigInteger.valueOf(epochSeconds);
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneOffset.UTC);

        // Mock a Converter that knows how to turn the BigInteger into a Long (epoch seconds)
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's conversion routine may ask for Long.class or Number.class; we cover both.
        Mockito.when(mockConverter.convert(Mockito.eq(bigInt), Mockito.eq(Long.class)))
               .thenReturn(epochSeconds);
        Mockito.when(mockConverter.convert(Mockito.eq(bigInt), Mockito.eq(Number.class)))
               .thenReturn(epochSeconds);

        // Mock the ConverterOptions so that getZoneId() returns UTC (avoids NPE inside the conversion code)
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the static conversion method
        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(bigInt, mockConverter);

        // Assert: the result matches the expected OffsetDateTime in UTC
        assertNotNull("Result should not be null", actual);
        assertThat(actual, is(equalTo(expected)));

        // Verify that the converter was asked for a Long conversion exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(bigInt), Mockito.eq(Long.class));
    }
}
