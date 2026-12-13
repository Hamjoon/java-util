package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class BigDecimalConversions_toLocalDate_5_STest {

    // Re‑use a single Converter instance for all calls – it provides the required options object.
    private final Converter converter = new Converter();

    @Test
    public void testToLocalDate() {
        // 1. Normal conversion: epoch day 0 should become 1970‑01‑01
        BigDecimal epochZero = BigDecimal.ZERO;
        LocalDate dateZero = BigDecimalConversions.toLocalDate(epochZero, converter);
        assertNotNull("Conversion of zero epoch should not be null", dateZero);
        assertEquals("Epoch day 0 must map to 1970-01-01", LocalDate.of(1970, 1, 1), dateZero);

        // 2. Positive epoch day: 18517 corresponds to 2020‑09‑01
        BigDecimal epochPositive = new BigDecimal("18517");
        LocalDate datePositive = BigDecimalConversions.toLocalDate(epochPositive, converter);
        assertNotNull(datePositive);
        assertEquals(LocalDate.of(2020, 9, 1), datePositive);

        // 3. Negative epoch day: -1 corresponds to 1969‑12‑31
        BigDecimal epochNegative = new BigDecimal("-1");
        LocalDate dateNegative = BigDecimalConversions.toLocalDate(epochNegative, converter);
        assertNotNull(dateNegative);
        assertEquals(LocalDate.of(1969, 12, 31), dateNegative);

        // 4. Null source should return null (no conversion possible)
        LocalDate nullResult = BigDecimalConversions.toLocalDate(null, converter);
        assertNull("Conversion of null should return null", nullResult);
    }
}
