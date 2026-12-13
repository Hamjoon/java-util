package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

public class DateConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Normal conversion: a known epoch millisecond value
        long epochMillis = 1_234_567_890_123L; // 2009-02-13T23:31:30.123Z
        Date date = new Date(epochMillis);

        BigDecimal actual = DateConversions.toBigDecimal(date, null);
        BigDecimal expected = new BigDecimal(epochMillis)
                .divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);

        assertEquals("BigDecimal conversion from Date is incorrect", expected, actual);

        // Edge case: passing a non‑Date should result in a ClassCastException
        try {
            DateConversions.toBigDecimal("not a date", null);
            fail("Expected ClassCastException when converting a non‑Date object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
