package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class BigIntegerConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // 1) Normal conversion: a BigInteger representing nanoseconds since midnight.
        BigInteger nanosSinceMidnight = new BigInteger("3661"); // 3 661 nanoseconds
        LocalTime expected = LocalTime.ofNanoOfDay(3661L);
        LocalTime actual = BigIntegerConversions.toLocalTime(nanosSinceMidnight, null);
        assertEquals("Conversion from nanoseconds should produce the correct LocalTime",
                expected, actual);

        // 2) Edge case: zero nanoseconds should map to MIDNIGHT.
        LocalTime midnight = BigIntegerConversions.toLocalTime(BigInteger.ZERO, null);
        assertEquals("Zero nanoseconds should map to MIDNIGHT", LocalTime.MIDNIGHT, midnight);

        // 3) Null input should safely return null (no exception).
        assertNull("Null input should return null",
                BigIntegerConversions.toLocalTime(null, null));

        // 4) Non‑BigInteger input – the method is expected to return null rather than throw.
        // (Using a simple String to verify graceful handling.)
        assertNull("Non‑BigInteger input should return null",
                BigIntegerConversions.toLocalTime("12345", null));

        // 5) Verify that a supplied Converter is not required for this conversion.
        // (We pass a mock to ensure the method does not attempt to use it.)
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime fromMock = BigIntegerConversions.toLocalTime(new BigInteger("7200"), mockConverter);
        LocalTime expectedFromMock = LocalTime.ofNanoOfDay(7200L);
        assertEquals("Conversion should ignore the Converter and produce correct time",
                expectedFromMock, fromMock);
    }
}
