package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toBigInteger(Object, Converter)}.
 */
public class LocalDateConversions_toBigInteger_12_STest {

    /**
     * Minimal {@link Converter} implementation used only to satisfy the
     * {@code toBigInteger} method signature.  The real conversion logic does
     * not depend on any options, so a stub that returns an empty {@link Options}
     * instance is sufficient.
     */
    private static final class DummyConverter implements Converter {
        @Override
        public Options getOptions() {
            // Return a fresh Options object – the conversion code only reads
            // from it and never mutates it.
            return new Options();
        }

        // All other methods of the Converter interface have default
        // implementations (or are not used by LocalDateConversions), so we
        // do not need to override them here.
    }

    private static final Converter DUMMY = new DummyConverter();

    @Test
    public void testToBigInteger() {
        // --- Normal conversion from LocalDate to BigInteger (epoch day) -----------------
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        BigInteger epochResult = LocalDateConversions.toBigInteger(epoch, DUMMY);
        assertEquals("Epoch day for 1970-01-01 should be 0", BigInteger.ZERO, epochResult);

        LocalDate nextDay = LocalDate.of(1970, 1, 2);
        BigInteger nextDayResult = LocalDateConversions.toBigInteger(nextDay, DUMMY);
        assertEquals("Epoch day for 1970-01-02 should be 1", BigInteger.ONE, nextDayResult);

        LocalDate arbitrary = LocalDate.of(2000, 1, 1);
        BigInteger expected = BigInteger.valueOf(arbitrary.toEpochDay());
        BigInteger actual = LocalDateConversions.toBigInteger(arbitrary, DUMMY);
        assertEquals("Epoch day for 2000-01-01 should match its long epoch day", expected, actual);

        // --- Null handling ------------------------------------------------------------
        assertNull("Conversion of null should return null",
                LocalDateConversions.toBigInteger(null, DUMMY));

        // --- Non‑LocalDate input (should also return null) ----------------------------
        Integer notADate = 42;
        assertNull("Conversion of a non‑LocalDate object should return null",
                LocalDateConversions.toBigInteger(notADate, DUMMY));
    }
}
