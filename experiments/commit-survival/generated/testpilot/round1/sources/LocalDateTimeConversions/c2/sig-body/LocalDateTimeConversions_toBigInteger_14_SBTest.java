package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.LocalDateTime;

public class LocalDateTimeConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // 2020‑01‑02T03:04:05.123456789Z  →  epoch seconds = 1 577 934 245, nanos = 123 456 789
        // Expected nanoseconds since epoch = 1 577 934 245 000 000 000 + 123 456 789
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 123456789);
        BigInteger result = LocalDateTimeConversions.toBigInteger(ldt, null);
        BigInteger expected = new BigInteger("1577934245123456789");
        assertEquals("Conversion of LocalDateTime to BigInteger failed", expected, result);
    }
}
