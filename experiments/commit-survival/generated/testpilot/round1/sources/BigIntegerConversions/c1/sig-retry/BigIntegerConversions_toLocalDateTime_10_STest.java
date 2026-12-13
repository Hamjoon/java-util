package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link BigIntegerConversions#toLocalDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDateTime_10_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known epoch‑second value wrapped in a BigInteger
        BigInteger epochSeconds = BigInteger.valueOf(1_600_000_000L); // 2020‑09‑13T12:26:40Z

        // Mock the Converter and its options so that the method can obtain a ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Expected LocalDateTime using the same conversion logic the library should employ:
        // Instant.ofEpochSecond → system default zone → LocalDateTime
        LocalDateTime expected = Instant.ofEpochSecond(epochSeconds.longValue())
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalDateTime();

        // Act – invoke the conversion method
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochSeconds, mockConverter);

        // Assert – the result must match the expected LocalDateTime
        assertEquals("Conversion from BigInteger epoch seconds to LocalDateTime failed", expected, actual);

        // Additional sanity check: converting zero should yield the epoch start in the default zone
        LocalDateTime epochStart = BigIntegerConversions.toLocalDateTime(BigInteger.ZERO, mockConverter);
        LocalDateTime expectedStart = Instant.ofEpochSecond(0L)
                                             .atZone(ZoneId.systemDefault())
                                             .toLocalDateTime();
        assertEquals("Zero epoch conversion did not produce the epoch start", expectedStart, epochStart);
    }
}
