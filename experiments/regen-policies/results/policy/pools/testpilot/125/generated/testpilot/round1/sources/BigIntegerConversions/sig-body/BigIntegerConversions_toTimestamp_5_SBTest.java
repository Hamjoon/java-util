package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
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

        // Test conversion of a specific millisecond value
        long millis = 1622548800123L; // 2021-06-01T12:00:00.123Z
        BigInteger bigMillis = BigInteger.valueOf(millis);
        Timestamp ts = BigIntegerConversions.toTimestamp(bigMillis, null);
        assertNotNull("Timestamp should not be null for non‑zero input", ts);
        assertEquals("Timestamp should preserve the exact millisecond value", millis, ts.getTime());
        assertEquals("Instant should correspond to the given milliseconds",
                Instant.ofEpochMilli(millis), ts.toInstant());
    }
}
