package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link BigIntegerConversions#toLocalDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDateTime_10_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Mock a Converter – the method under test does not depend on any specific
        // behavior of the converter for the inputs we use, but the signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. When the source object is a BigInteger representing epoch‑millis the
        //    method should return the corresponding LocalDateTime (UTC).
        // --------------------------------------------------------------------
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        BigInteger epochMillis = BigInteger.valueOf(zoned.toInstant().toEpochMilli());

        LocalDateTime fromBig = BigIntegerConversions.toLocalDateTime(epochMillis, converter);
        assertEquals("LocalDateTime extracted from epoch‑millis should match",
                     zoned.toLocalDateTime(), fromBig);

        // --------------------------------------------------------------------
        // 2. When the source object is already a LocalDateTime the method should
        //    simply return it unchanged.
        // --------------------------------------------------------------------
        LocalDateTime original = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        LocalDateTime fromLocal = BigIntegerConversions.toLocalDateTime(original, converter);
        assertSame("LocalDateTime input should be returned as‑is", original, fromLocal);

        // --------------------------------------------------------------------
        // 3. Verify that the method never returns null for the valid inputs above.
        // --------------------------------------------------------------------
        assertThat("Result must not be null", fromBig, Matchers.notNullValue());
        assertThat("Result must not be null", fromLocal, Matchers.notNullValue());
    }
}
