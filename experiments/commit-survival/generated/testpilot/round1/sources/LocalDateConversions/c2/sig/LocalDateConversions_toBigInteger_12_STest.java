package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toBigInteger(Object, Converter)}.
 */
public class LocalDateConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // 1. Null source should return null (no conversion performed)
        assertNull("Converting null should return null", LocalDateConversions.toBigInteger(null, null));

        // 2. Convert the epoch LocalDate (1970‑01‑01) – its epoch day is 0, so result must be BigInteger.ZERO
        LocalDate epochDate = LocalDate.of(1970, 1, 1);
        BigInteger epochResult = LocalDateConversions.toBigInteger(epochDate, Mockito.mock(Converter.class));
        assertEquals("Epoch date should convert to BigInteger.ZERO", BigInteger.ZERO, epochResult);

        // 3. Convert a non‑epoch date and verify the value matches the epoch‑day count
        LocalDate sampleDate = LocalDate.of(2000, 2, 29); // leap day
        long expectedEpochDay = sampleDate.toEpochDay(); // signed days since 1970‑01‑01
        BigInteger expected = BigInteger.valueOf(expectedEpochDay);
        BigInteger actual = LocalDateConversions.toBigInteger(sampleDate, null);
        assertEquals("Conversion should match the LocalDate's epoch day", expected, actual);
    }
}
