package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.math.BigInteger;

public class LocalDateTimeConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // Null input should return null
        assertNull(LocalDateTimeConversions.toBigInteger(null, null));

        // A known LocalDateTime – conversion should equal the epoch‑seconds as a BigInteger (UTC)
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 14, 15, 9, 26);
        BigInteger expected = BigInteger.valueOf(ldt.toEpochSecond(ZoneOffset.UTC));
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, null);

        assertEquals("Conversion of LocalDateTime to BigInteger did not match expected epoch seconds",
                     expected, actual);
    }
}
