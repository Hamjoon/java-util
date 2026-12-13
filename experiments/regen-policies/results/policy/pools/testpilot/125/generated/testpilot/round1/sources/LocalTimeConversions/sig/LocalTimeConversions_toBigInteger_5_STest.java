package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalTimeConversions_toBigInteger_5_STest {

    @Test
    public void testToBigInteger() {
        // Verify conversion of a concrete LocalTime to its nanosecond‑of‑day representation as BigInteger
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());

        // The method under test should ignore the Converter argument for LocalTime values
        BigInteger actual = LocalTimeConversions.toBigInteger(time, (Converter) null);
        assertEquals("BigInteger conversion of LocalTime is incorrect", expected, actual);

        // Verify that a null source value yields null (no conversion performed)
        assertNull("Conversion of null should return null", LocalTimeConversions.toBigInteger(null, (Converter) null));
    }
}
