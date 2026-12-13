package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Duration;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toDuration_13_STest {

    @Test
    public void testToDuration() {
        // ---- Numeric conversion (BigInteger -> Duration) ----
        // BigInteger is interpreted as nanoseconds by the conversion method.
        BigInteger bigInt = BigInteger.valueOf(15);
        Duration durationFromBigInt = BigIntegerConversions.toDuration(bigInt, null);
        // Expect 15 nanoseconds, which is represented as PT0.000000015S
        assertEquals(Duration.ofNanos(15), durationFromBigInt);

        // ---- Non‑numeric conversion using a mocked Converter ----
        // Simulate converting a String representation of a Duration.
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "PT30S";                     // ISO‑8601 duration string (30 seconds)
        Duration expectedDuration = Duration.parse(isoString);

        // Configure the mock to return the expected Duration when asked.
        Mockito.when(mockConverter.convert(isoString, Duration.class))
               .thenReturn(expectedDuration);

        Duration durationFromString = BigIntegerConversions.toDuration(isoString, mockConverter);
        assertEquals(expectedDuration, durationFromString);

        // Verify that the mock was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter).convert(isoString, Duration.class);
    }
}
