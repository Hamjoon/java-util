package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.math.BigInteger;

public class LocalTimeConversions_toBigInteger_5_SBTest {

    @Test
    public void testToBigInteger() {
        // Normal conversion: LocalTime -> BigInteger (nanoseconds of day)
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());
        BigInteger actual = LocalTimeConversions.toBigInteger(time, null);
        assertEquals("BigInteger conversion should match nanoseconds of day", expected, actual);

        // Null source should result in NullPointerException (cast on null)
        try {
            LocalTimeConversions.toBigInteger(null, null);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException ignored) {
            // Expected path
        }

        // Wrong type should result in ClassCastException
        try {
            LocalTimeConversions.toBigInteger("not a LocalTime", null);
            fail("Expected ClassCastException when source object is not a LocalTime");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}
