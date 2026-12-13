package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.UUID;

public class BigDecimalConversions_toUUID_14_SBTest {

    @Test
    public void testToUUID() {
        // ----- happy path: a valid BigDecimal (zero) should be converted to the zero UUID -----
        BigDecimal zero = new BigDecimal("0");
        UUID result = BigDecimalConversions.toUUID(zero, null);
        // The expected UUID for a zero‑valued BigInteger is the UUID with both most/least bits = 0
        UUID expectedZeroUuid = new UUID(0L, 0L);
        assertEquals("Conversion of BigDecimal zero should yield the zero UUID", expectedZeroUuid, result);

        // ----- error path: passing a non‑BigDecimal should result in a ClassCastException -----
        Object notABigDecimal = "not a number";
        try {
            BigDecimalConversions.toUUID(notABigDecimal, null);
            fail("Expected ClassCastException when passing a non‑BigDecimal object");
        } catch (ClassCastException e) {
            // expected exception – test passes
            assertTrue(e.getMessage().contains("java.math.BigDecimal"));
        }
    }
}
