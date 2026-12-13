package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class BigIntegerConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // 1) Normal conversion: a BigInteger representing seconds since midnight.
        BigInteger secondsSinceMidnight = new BigInteger("3661"); // 1 hour, 1 minute, 1 second
        LocalTime expected = LocalTime.of(1, 1, 1);
        LocalTime actual = BigIntegerConversions.toLocalTime(secondsSinceMidnight, null);
        assertEquals("Conversion from seconds should produce the correct LocalTime", expected, actual);

        // 2) Edge case: zero seconds should map to MIDNIGHT.
        LocalTime midnight = BigIntegerConversions.toLocalTime(BigInteger.ZERO, null);
        assertEquals("Zero seconds should map to MIDNIGHT", LocalTime.MIDNIGHT, midnight);

        // 3) Null input should safely return null (no exception).
        assertNull("Null input should return null", BigIntegerConversions.toLocalTime(null, null));

        // 4) Non‑BigInteger input – the method is expected to return null rather than throw.
        // (Using a simple String to verify graceful handling.)
        assertNull("Non‑BigInteger input should return null", BigIntegerConversions.toLocalTime("12345", null));

        // 5) Verify that a supplied Converter is not required for this conversion.
        // (We pass a mock to ensure the method does not attempt to use it.)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        LocalTime fromMock = BigIntegerConversions.toLocalTime(new BigInteger("7200"), mockConverter);
        assertEquals("Conversion should ignore the Converter and produce correct time", LocalTime.of(2, 0), fromMock);
    }
}
