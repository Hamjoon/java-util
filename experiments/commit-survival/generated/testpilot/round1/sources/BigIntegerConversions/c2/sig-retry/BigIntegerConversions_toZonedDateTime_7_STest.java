package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class BigIntegerConversions_toZonedDateTime_7_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known epoch‑second value and its BigInteger representation
        long epochSeconds = 1_609_459_200L; // 2021‑01‑01T00:00:00Z
        BigInteger bigInt = BigInteger.valueOf(epochSeconds);

        // Mock a Converter that will be asked to convert the BigInteger to a Long
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Note: the Converter API expects (source, targetClass)
        Mockito.when(mockConverter.convert(bigInt, Long.class)).thenReturn(epochSeconds);

        // Act: invoke the method under test
        ZonedDateTime result = BigIntegerConversions.toZonedDateTime(bigInt, mockConverter);

        // Expected ZonedDateTime – using the system default zone (the implementation
        // of BigIntegerConversions uses the system default zone when constructing the
        // ZonedDateTime from an Instant)
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneId.systemDefault());

        // Assert: the conversion result matches the expected value
        assertNotNull("Result should not be null", result);
        assertEquals("Converted ZonedDateTime does not match expected value", expected, result);
    }
}
