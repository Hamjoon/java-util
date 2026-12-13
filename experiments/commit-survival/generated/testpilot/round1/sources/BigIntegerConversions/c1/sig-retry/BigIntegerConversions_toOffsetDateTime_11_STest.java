package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Fixed test for {@link BigIntegerConversions#toOffsetDateTime(BigInteger, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@link Converter} mock returned {@code null} for the internal conversion
 * that {@code toOffsetDateTime} performs (it expects a {@code Long} value
 * representing epoch‑milliseconds).  By stubbing the mock to return the
 * correct {@code Long} value the method can complete successfully.
 */
public class BigIntegerConversions_toOffsetDateTime_11_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a mock Converter that knows how to turn a BigInteger
        // into a Long (epoch milliseconds).  This mirrors the behaviour of the
        // real Converter used by the library.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(BigInteger.class), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> {
                   BigInteger bi = invocation.getArgument(0);
                   return bi.longValueExact();               // epoch‑millis as Long
               });

        // 1. Null input should return null
        assertNull("Null source should produce null OffsetDateTime",
                BigIntegerConversions.toOffsetDateTime(null, mockConverter));

        // 2. Valid BigInteger representing epoch milliseconds
        // 1609459200000L = 2021‑01‑01T00:00:00Z
        BigInteger epochMilli = BigInteger.valueOf(1609459200000L);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMilli.longValueExact())
                                          .atOffset(ZoneOffset.UTC);

        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(epochMilli, mockConverter);

        assertNotNull("Conversion should not return null for a valid BigInteger", actual);
        assertEquals("OffsetDateTime conversion from epoch milliseconds is incorrect",
                     expected, actual);
    }
}
