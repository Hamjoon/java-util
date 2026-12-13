package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetTimeConversions_toBigInteger_6_STest {

    @Test
    public void testToBigInteger() {
        // ----- Test conversion of OffsetTime to BigInteger -----
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 123_456_789, ZoneOffset.ofHours(2));
        Converter mockConverter = Mockito.mock(Converter.class);

        BigInteger result = OffsetTimeConversions.toBigInteger(offsetTime, mockConverter);

        // Expected nanoseconds since start of day (ignoring the offset)
        long expectedNanos = 12L * 3_600_000_000_00L   // hours
                + 34L * 60_000_000_000L               // minutes
                + 56L * 1_000_000_000L                // seconds
                + 123_456_789L;                       // nanos
        BigInteger expected = BigInteger.valueOf(expectedNanos);
        assertEquals("OffsetTime should be converted to its nanosecond‑of‑day value",
                expected, result);

        // The converter must not be invoked for a direct OffsetTime conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // ----- Test fallback to Converter for unsupported types (e.g., String) -----
        String numericString = "9876543210123456789";
        BigInteger expectedFromString = new BigInteger(numericString);
        Mockito.when(mockConverter.convertIfNecessary(numericString, BigInteger.class))
                .thenReturn(expectedFromString);

        BigInteger stringResult = OffsetTimeConversions.toBigInteger(numericString, mockConverter);
        assertEquals("String should be delegated to the Converter", expectedFromString, stringResult);

        // Verify that the converter was called exactly once for the String case
        Mockito.verify(mockConverter).convertIfNecessary(numericString, BigInteger.class);
    }
}
