package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.math.BigInteger;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act: convert the ZonedDateTime to a BigInteger
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, mockConverter);

        // Assert: the conversion should yield the epoch‑seconds as a BigInteger
        BigInteger expected = BigInteger.valueOf(zdt.toInstant().getEpochSecond());
        assertEquals("ZonedDateTime should be converted to its epoch‑seconds as BigInteger", expected, actual);
    }
}
