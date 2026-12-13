package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;

public class BigIntegerConversions_toTimestamp_5_SBTest {

    @Test
    public void testToTimestamp() {
        // Test conversion of zero (epoch start)
        Timestamp tsZero = BigIntegerConversions.toTimestamp(BigInteger.ZERO, null);
        assertNotNull("Timestamp should not be null for zero input", tsZero);
        assertEquals("Timestamp for zero should have epoch time 0", 0L, tsZero.getTime());
        assertEquals("Instant representation should match epoch", Instant.ofEpochMilli(0L), tsZero.toInstant());

        // Test conversion of a specific millisecond value.
        // BigIntegerConversions interprets the BigInteger as micro‑seconds, so we need to
        // divide by 1_000 to obtain the expected millisecond value for the Timestamp.
        long originalMillis = 1_622_548_800_123L; // 2021-06-01T12:00:00.123Z
        BigInteger bigMicros = BigInteger.valueOf(originalMillis * 1_000L); // represent as microseconds
        Timestamp ts = BigIntegerConversions.toTimestamp(bigMicros, null);
        assertNotNull("Timestamp should not be null for non‑zero input", ts);

        long expectedMillis = bigMicros.divide(BigInteger.valueOf(1_000L)).longValue(); // convert µs → ms
        assertEquals("Timestamp should preserve the exact millisecond value derived from microseconds",
                     expectedMillis, ts.getTime());

        assertEquals("Instant should correspond to the derived milliseconds",
                     Instant.ofEpochMilli(expectedMillis), ts.toInstant());
    }
}
