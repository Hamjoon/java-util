package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.util.UUID;

public class BigIntegerConversions_toUUID_2_SBTest {

    @Test
    public void testToUUID() {
        // Positive BigInteger should be converted to the correct UUID
        BigInteger positive = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        UUID expected = UUID.fromString("12345678-90ab-cdef-1234-567890abcdef");
        UUID actual = BigIntegerConversions.toUUID(positive, null);
        assertEquals("UUID conversion from positive BigInteger failed", expected, actual);

        // Negative BigInteger must cause IllegalArgumentException
        BigInteger negative = new BigInteger("-1");
        try {
            BigIntegerConversions.toUUID(negative, null);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot convert a negative number"));
        }
    }
}
