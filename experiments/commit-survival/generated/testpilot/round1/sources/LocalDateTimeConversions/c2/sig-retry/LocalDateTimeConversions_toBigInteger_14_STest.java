package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // Use a real Converter instance (its options are non‑null and contain a default ZoneId)
        Converter converter = new Converter();

        // Epoch start (1970‑01‑01T00:00:00) should convert to 0
        LocalDateTime epochStart = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
        BigInteger resultZero = LocalDateTimeConversions.toBigInteger(epochStart, converter);
        assertEquals(BigInteger.ZERO, resultZero);

        // One second after epoch should convert to 1
        LocalDateTime oneSecondLater = LocalDateTime.of(1970, 1, 1, 0, 0, 1);
        BigInteger resultOne = LocalDateTimeConversions.toBigInteger(oneSecondLater, converter);
        assertEquals(BigInteger.ONE, resultOne);
    }
}
