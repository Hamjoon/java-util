package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Year;

import static org.junit.Assert.*;

public class YearConversions_toBigDecimal_10_SBTest {

    @Test
    public void testToBigDecimal() {
        // Direct Year input – should be converted to a BigDecimal with the same value
        assertEquals(BigDecimal.valueOf(2020), YearConversions.toBigDecimal(Year.of(2020), null));

        // Year created from a valid string – should be parsed and converted
        assertEquals(BigDecimal.valueOf(1999), YearConversions.toBigDecimal(Year.parse("1999"), null));

        // Negative year – ensure sign is preserved
        assertEquals(BigDecimal.valueOf(-42), YearConversions.toBigDecimal(Year.of(-42), null));

        // Zero – edge case
        assertEquals(BigDecimal.ZERO, YearConversions.toBigDecimal(Year.of(0), null));

        // Very large year – verify that the conversion does not overflow (max supported by java.time.Year)
        Year maxYear = Year.of(999_999_999);
        assertEquals(BigDecimal.valueOf(999_999_999), YearConversions.toBigDecimal(maxYear, null));
    }
}
