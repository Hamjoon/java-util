package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.math.BigInteger;

/**
 * Tests for {@link ZonedDateTimeConversions#toBigInteger(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Null handling – should return null when the source object is null.
        assertNull("Conversion of null should return null", ZonedDateTimeConversions.toBigInteger(null, null));

        // Normal conversion – a ZonedDateTime should be converted to a BigInteger representing
        // the epoch seconds of the underlying Instant.
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneId.of("UTC"));
        BigInteger expected = BigInteger.valueOf(zdt.toInstant().getEpochSecond());

        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, null);
        assertNotNull("Result should not be null for a valid ZonedDateTime", actual);
        assertEquals("ZonedDateTime should be converted to epoch seconds as BigInteger", expected, actual);
    }
}
