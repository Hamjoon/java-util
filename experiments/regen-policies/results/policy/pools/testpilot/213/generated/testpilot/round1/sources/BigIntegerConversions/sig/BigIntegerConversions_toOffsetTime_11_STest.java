package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.OffsetTime;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.junit.Assert.*;

public class BigIntegerConversions_toOffsetTime_11_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange: a BigInteger representing 1 hour in milliseconds since the epoch
        BigInteger millis = BigInteger.valueOf(3_600_000L); // 1 hour = 3,600,000 ms

        // Act: invoke the conversion method (converter argument is not needed for this path)
        OffsetTime actual = BigIntegerConversions.toOffsetTime(millis, null);

        // Assert: the result should be the OffsetTime at UTC corresponding to the instant
        OffsetTime expected = Instant.ofEpochMilli(3_600_000L)
                                    .atOffset(ZoneOffset.UTC)
                                    .toOffsetTime();

        assertEquals("OffsetTime conversion from BigInteger milliseconds failed", expected, actual);
    }
}
