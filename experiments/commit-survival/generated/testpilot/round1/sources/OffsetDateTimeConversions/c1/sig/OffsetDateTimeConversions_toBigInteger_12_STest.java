package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toBigInteger(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a Converter mock (not used by the method for OffsetDateTime)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Epoch start – should convert to BigInteger.ZERO
        OffsetDateTime epoch = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        BigInteger epochResult = OffsetDateTimeConversions.toBigInteger(epoch, mockConverter);
        assertEquals("Epoch conversion should be zero", BigInteger.ZERO, epochResult);

        // 2. A non‑trivial OffsetDateTime with a positive offset
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        // Expected value: the number of seconds since the epoch (ignoring nanos)
        BigInteger expected = BigInteger.valueOf(odt.toInstant().getEpochSecond());

        // Act
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, mockConverter);

        // Assert
        assertEquals("Conversion should match epoch seconds as BigInteger", expected, actual);
    }
}
