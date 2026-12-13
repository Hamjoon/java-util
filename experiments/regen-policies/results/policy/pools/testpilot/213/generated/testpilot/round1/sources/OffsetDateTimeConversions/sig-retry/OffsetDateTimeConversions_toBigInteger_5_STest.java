package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class OffsetDateTimeConversions_toBigInteger_5_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – an OffsetDateTime that will be converted to epoch‑nanoseconds
        OffsetDateTime odt = OffsetDateTime.of(2021, 5, 15, 12, 30, 45, 0, ZoneOffset.UTC);
        // OffsetDateTimeConversions.toBigInteger returns epoch nanoseconds, not seconds
        BigInteger expectedFromOffsetDateTime = BigInteger.valueOf(odt.toInstant().getEpochSecond())
                                                          .multiply(BigInteger.valueOf(1_000_000_000L));

        // Arrange – a numeric String that should be parsed as a BigInteger
        String numericString = "12345678901234567890";
        BigInteger expectedFromString = new BigInteger(numericString);

        // A mock Converter – the current implementation of toBigInteger does not use it,
        // but the method signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – conversion from OffsetDateTime
        BigInteger actualFromOffsetDateTime = OffsetDateTimeConversions.toBigInteger(odt, converter);
        assertEquals("OffsetDateTime should be converted to epoch‑nanoseconds as BigInteger",
                expectedFromOffsetDateTime, actualFromOffsetDateTime);

        // Act & Assert – conversion from a numeric String
        BigInteger actualFromString = OffsetDateTimeConversions.toBigInteger(numericString, converter);
        assertEquals("Numeric String should be parsed into a BigInteger",
                expectedFromString, actualFromString);
    }
}
