package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;

import static org.junit.Assert.assertEquals;

public class TimestampConversions_toBigInteger_3_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a Timestamp representing 1 234 milliseconds after the epoch
        Timestamp ts = new Timestamp(1234L);
        // The Converter is not used by the current implementation, but we must supply one
        Converter converter = Mockito.mock(Converter.class);

        // Act: convert the Timestamp to a BigInteger (nanoseconds since epoch)
        BigInteger actual = TimestampConversions.toBigInteger(ts, converter);

        // Expected: 1 234 ms = 1 234 000 000 ns
        BigInteger expected = BigInteger.valueOf(1234L * 1_000_000L);

        // Assert
        assertEquals(expected, actual);
    }
}
