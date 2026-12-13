package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toBigInteger(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known OffsetDateTime and its expected epoch‑second as BigInteger
        OffsetDateTime known = OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        BigInteger expected = BigInteger.valueOf(known.toInstant().getEpochSecond());

        // Mock a Converter – not actually used by the current implementation,
        // but kept to match the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test with the OffsetDateTime directly.
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(known, mockConverter);

        // Assert: the result matches the expected epoch‑second value.
        assertEquals("The BigInteger conversion should equal the epoch seconds of the OffsetDateTime",
                     expected, actual);
    }
}
