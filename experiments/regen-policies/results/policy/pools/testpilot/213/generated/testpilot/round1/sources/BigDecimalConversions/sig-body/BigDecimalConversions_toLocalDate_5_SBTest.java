package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // 1. Null input should return null
        assertNull("Null source should produce null LocalDate", BigDecimalConversions.toLocalDate(null, null));

        // 2. Zero (epoch) should map to 1970‑01‑01
        BigDecimal epoch = BigDecimal.ZERO;
        LocalDate epochDate = BigDecimalConversions.toLocalDate(epoch, null);
        assertEquals("Epoch should be 1970-01-01", LocalDate.of(1970, 1, 1), epochDate);

        // 3. A known epoch‑millisecond value (2021‑01‑01T00:00:00Z) should map to 2021‑01‑01
        BigDecimal millis20210101 = new BigDecimal("1609459200000"); // 2021‑01‑01 00:00:00 UTC
        LocalDate date20210101 = BigDecimalConversions.toLocalDate(millis20210101, null);
        assertEquals("1609459200000 ms should be 2021-01-01", LocalDate.of(2021, 1, 1), date20210101);
    }
}
