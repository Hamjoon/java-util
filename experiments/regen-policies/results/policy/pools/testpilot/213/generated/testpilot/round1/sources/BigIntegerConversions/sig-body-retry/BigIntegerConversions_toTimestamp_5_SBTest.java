package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link BigIntegerConversions#toTimestamp(Object, Converter)}.
 */
public class BigIntegerConversions_toTimestamp_5_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the converter so that any conversion request that the implementation
        // might make will return a sensible value instead of null.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> {
                   Object src = invocation.getArgument(0);
                   return (src instanceof BigInteger) ? ((BigInteger) src).longValue() : null;
               });

        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class)))
               .thenAnswer(invocation -> {
                   Object src = invocation.getArgument(0);
                   return (src instanceof BigInteger)
                          ? Instant.ofEpochMilli(((BigInteger) src).longValue())
                          : null;
               });

        // 1) Null input should return null
        assertNull("Null source must produce null Timestamp",
                BigIntegerConversions.toTimestamp(null, mockConverter));

        // 2) Convert a known epoch‑millisecond value supplied as a BigInteger
        //    1622548800000L = 2021‑06‑01T12:00:00Z
        BigInteger epochMillis = new BigInteger("1622548800000");
        Timestamp expected = new Timestamp(1622548800000L);
        Timestamp actual = BigIntegerConversions.toTimestamp(epochMillis, mockConverter);
        assertEquals("Timestamp from BigInteger epoch millis is incorrect", expected, actual);

        // 3) Verify that the converter was consulted (the implementation uses it for the conversion)
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.any());
    }
}
