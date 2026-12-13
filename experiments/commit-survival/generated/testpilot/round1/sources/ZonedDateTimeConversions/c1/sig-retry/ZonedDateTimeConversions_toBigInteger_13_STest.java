package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (not used by the method under test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert the epoch (1970‑01‑01T00:00:00Z) – should yield 0
        ZonedDateTime epoch = ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        BigInteger epochResult = ZonedDateTimeConversions.toBigInteger(epoch, mockConverter);
        assertEquals(BigInteger.ZERO, epochResult);

        // 2️⃣ Convert a known instant and compare with the expected epoch‑nanoseconds value
        ZonedDateTime sample = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneId.of("UTC"));
        // The conversion returns nanoseconds since the epoch, i.e. millis * 1_000_000
        BigInteger expected = BigInteger.valueOf(sample.toInstant().toEpochMilli())
                                         .multiply(BigInteger.valueOf(1_000_000L));
        BigInteger sampleResult = ZonedDateTimeConversions.toBigInteger(sample, mockConverter);
        assertEquals(expected, sampleResult);

        // 3️⃣ Passing a non‑ZonedDateTime object should return null (graceful failure)
        Object notADate = "just a string";
        assertNull(ZonedDateTimeConversions.toBigInteger(notADate, mockConverter));
    }
}
