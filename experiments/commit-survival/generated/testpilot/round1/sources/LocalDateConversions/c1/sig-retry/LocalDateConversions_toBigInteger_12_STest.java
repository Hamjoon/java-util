package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link LocalDateConversions#toBigInteger(Object, Converter)}.
 */
public class LocalDateConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // -----------------------------------------------------------------
        // Arrange – a mock Converter that returns a non‑null ConverterOptions
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The implementation only needs a ZoneId; any non‑null value works.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // -----------------------------------------------------------------
        // 1. Convert a LocalDate (epoch day 0) → BigInteger.ZERO
        // -----------------------------------------------------------------
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        BigInteger resultEpoch = LocalDateConversions.toBigInteger(epoch, mockConverter);
        assertEquals("LocalDate 1970‑01‑01 should convert to BigInteger.ZERO",
                     BigInteger.ZERO, resultEpoch);

        // -----------------------------------------------------------------
        // 2. Convert another LocalDate and verify the epoch‑day conversion
        // -----------------------------------------------------------------
        LocalDate date2000 = LocalDate.of(2000, 1, 1);
        long epochDay2000 = date2000.toEpochDay();               // days since 1970‑01‑01
        BigInteger expected2000 = BigInteger.valueOf(epochDay2000);
        BigInteger result2000 = LocalDateConversions.toBigInteger(date2000, mockConverter);
        assertEquals("LocalDate 2000‑01‑01 should convert to its epoch‑day as BigInteger",
                     expected2000, result2000);

        // -----------------------------------------------------------------
        // 3. Convert a numeric String – the method should parse it as a BigInteger
        // -----------------------------------------------------------------
        String numericString = "12345678901234567890";
        BigInteger expectedFromString = new BigInteger(numericString);
        BigInteger resultFromString = LocalDateConversions.toBigInteger(numericString, mockConverter);
        assertEquals("String representation of a number should be parsed to BigInteger",
                     expectedFromString, resultFromString);

        // -----------------------------------------------------------------
        // 4. Convert a Number (Long) – should be converted to a BigInteger with the same value
        // -----------------------------------------------------------------
        Long longValue = 9876543210L;
        BigInteger expectedFromLong = BigInteger.valueOf(longValue);
        BigInteger resultFromLong = LocalDateConversions.toBigInteger(longValue, mockConverter);
        assertEquals("Long value should be converted to an equivalent BigInteger",
                     expectedFromLong, resultFromLong);
    }
}
