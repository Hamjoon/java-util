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

        // Mock a Converter that will convert a String into the known OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("2020-01-01T00:00:00Z", OffsetDateTime.class))
               .thenReturn(known);

        // Act: invoke the method under test with a String input and the mocked Converter
        BigInteger actual = OffsetDateTimeConversions.toBigInteger("2020-01-01T00:00:00Z", mockConverter);

        // Assert: the result matches the expected epoch‑second value
        assertEquals("The BigInteger conversion should equal the epoch seconds of the OffsetDateTime",
                     expected, actual);
    }
}
