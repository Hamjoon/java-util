package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import java.time.LocalTime;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class LocalTimeConversions_toBigInteger_5_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a LocalTime with a known nanosecond-of-day value
        LocalTime time = LocalTime.of(12, 34, 56, 123_456_789);
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());

        // Act: convert the LocalTime to a BigInteger using the method under test
        BigInteger actual = LocalTimeConversions.toBigInteger(time, null);

        // Assert: the conversion result must equal the nanosecond‑of‑day value as a BigInteger
        assertEquals("The BigInteger conversion of LocalTime should equal its nanosecond‑of‑day value",
                     expected, actual);
    }
}
