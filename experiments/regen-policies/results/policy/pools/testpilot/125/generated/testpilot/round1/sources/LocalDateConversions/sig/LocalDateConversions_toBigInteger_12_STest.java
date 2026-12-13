package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.math.BigInteger;

/**
 * Tests for {@link LocalDateConversions#toBigInteger(Object, Converter)}.
 */
public class LocalDateConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // --- Normal conversion from LocalDate to BigInteger (epoch day) -----------------
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        BigInteger epochResult = LocalDateConversions.toBigInteger(epoch, null);
        assertEquals("Epoch day for 1970-01-01 should be 0", BigInteger.ZERO, epochResult);

        LocalDate nextDay = LocalDate.of(1970, 1, 2);
        BigInteger nextDayResult = LocalDateConversions.toBigInteger(nextDay, null);
        assertEquals("Epoch day for 1970-01-02 should be 1", BigInteger.ONE, nextDayResult);

        LocalDate arbitrary = LocalDate.of(2000, 1, 1);
        BigInteger expected = BigInteger.valueOf(arbitrary.toEpochDay());
        BigInteger actual = LocalDateConversions.toBigInteger(arbitrary, null);
        assertEquals("Epoch day for 2000-01-01 should match its long epoch day", expected, actual);

        // --- Null handling ------------------------------------------------------------
        assertNull("Conversion of null should return null", LocalDateConversions.toBigInteger(null, null));

        // --- Non‑LocalDate input (should also return null) ----------------------------
        Integer notADate = 42;
        assertNull("Conversion of a non‑LocalDate object should return null", 
                   LocalDateConversions.toBigInteger(notADate, null));
    }
}
