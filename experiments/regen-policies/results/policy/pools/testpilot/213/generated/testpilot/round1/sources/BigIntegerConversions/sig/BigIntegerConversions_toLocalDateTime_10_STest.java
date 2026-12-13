package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneOffset;

public class BigIntegerConversions_toLocalDateTime_10_STest {

    @Test
    public void testToLocalDateTime() {
        // Epoch seconds for 2021‑01‑01T00:00:00Z
        BigInteger epochSeconds = BigInteger.valueOf(1609459200L);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC);

        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochSeconds, null);

        assertEquals("Conversion from BigInteger epoch seconds to LocalDateTime failed", expected, actual);
    }
}
