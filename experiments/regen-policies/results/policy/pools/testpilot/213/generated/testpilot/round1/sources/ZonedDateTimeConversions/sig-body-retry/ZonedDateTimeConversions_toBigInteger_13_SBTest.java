package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known ZonedDateTime and a real Converter instance
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneId.of("UTC"));
        Converter converter = new Converter(new ConverterOptions());

        // Act – invoke the method under test
        BigInteger result = ZonedDateTimeConversions.toBigInteger(zdt, converter);

        // Assert – the result must be identical to the Instant‑based conversion
        BigInteger expected = InstantConversions.toBigInteger(zdt.toInstant(), converter);
        assertEquals("ZonedDateTimeConversions.toBigInteger should delegate to InstantConversions",
                     expected, result);

        // Additional check – null input should yield null (consistent with the implementation)
        assertNull("Null input must return null",
                   ZonedDateTimeConversions.toBigInteger(null, converter));
    }
}
