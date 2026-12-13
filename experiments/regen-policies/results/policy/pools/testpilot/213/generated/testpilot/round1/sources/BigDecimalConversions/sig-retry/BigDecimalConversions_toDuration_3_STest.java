package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#toDuration(Object, Converter)}.
 *
 * The current implementation of {@code BigDecimalConversions.toDuration} expects the
 * first argument to be a {@link BigDecimal}.  If a different type is supplied a
 * {@link ClassCastException} is thrown.  This test therefore verifies the
 * successful conversion of a {@code BigDecimal} representing seconds (including a
 * fractional part) into a {@link Duration}.
 */
public class BigDecimalConversions_toDuration_3_STest {

    @Test
    public void testToDurationFromBigDecimal() {
        // 2.75 seconds = 2 seconds + 750 000 000 nanoseconds
        BigDecimal bd = new BigDecimal("2.75");
        Duration expected = Duration.ofSeconds(2, 750_000_000);
        Duration actual = BigDecimalConversions.toDuration(bd, null);
        assertEquals("BigDecimal should be converted to the correct Duration", expected, actual);
    }
}
