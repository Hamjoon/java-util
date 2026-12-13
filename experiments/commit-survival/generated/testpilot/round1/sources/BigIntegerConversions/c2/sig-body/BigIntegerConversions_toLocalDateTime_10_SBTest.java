package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // 1. When the source object is a ZonedDateTime the method should return
        //    the same LocalDateTime component (i.e. the date‑time without the zone).
        // --------------------------------------------------------------------
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        LocalDateTime fromZoned = BigIntegerConversions.toLocalDateTime(zoned, converter);
        assertEquals("LocalDateTime extracted from ZonedDateTime should match",
                     zoned.toLocalDateTime(), fromZoned);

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
        assertThat("Result must not be null", fromZoned, Matchers.notNullValue());
        assertThat("Result must not be null", fromLocal, Matchers.notNullValue());
    }
}
