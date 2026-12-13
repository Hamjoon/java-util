package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BigIntegerConversions_toUUID_2_SBTest {

    @Test
    public void testToUUID() {
        // Positive BigInteger conversion
        BigInteger positive = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        UUID actual = BigIntegerConversions.toUUID(positive, null);
        UUID expected = UUID.fromString("12345678-90ab-cdef-1234-567890abcdef");
        assertEquals("UUID conversion from positive BigInteger failed", expected, actual);

        // Negative BigInteger should throw IllegalArgumentException
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toUUID(negative, null);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("Cannot convert a negative number"));
        }
    }
}
