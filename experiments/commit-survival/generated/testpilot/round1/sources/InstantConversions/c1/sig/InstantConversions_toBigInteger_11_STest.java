package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Instant;
import org.mockito.Mockito;

public class InstantConversions_toBigInteger_11_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – it will not be used for the cases we test,
        // but it satisfies the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return null.
        assertNull(InstantConversions.toBigInteger(null, converter));

        // 2. Input that is already a BigInteger should be returned unchanged.
        BigInteger original = new BigInteger("12345678901234567890");
        assertSame("BigInteger instance should be returned unchanged",
                original,
                InstantConversions.toBigInteger(original, converter));

        // 3. Numeric types (Long) should be converted to a BigInteger with the same value.
        Long longValue = 42L;
        assertEquals("Long should be converted to BigInteger",
                BigInteger.valueOf(longValue),
                InstantConversions.toBigInteger(longValue, converter));

        // 4. String containing a valid integer should be parsed to a BigInteger.
        String numericString = "99";
        assertEquals("String numeric value should be parsed to BigInteger",
                BigInteger.valueOf(99L),
                InstantConversions.toBigInteger(numericString, converter));

        // 5. java.time.Instant should be converted to its epoch‑second value as a BigInteger.
        Instant instant = Instant.ofEpochSecond(12345L);
        assertEquals("Instant should be converted to epoch‑seconds as BigInteger",
                BigInteger.valueOf(12345L),
                InstantConversions.toBigInteger(instant, converter));
    }
}
