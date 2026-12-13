package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.Assert.*;

public class InstantConversions_toBigInteger_11_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (the method under test does not depend on its behavior for the cases we cover)
        Converter converter = org.mockito.Mockito.mock(Converter.class);

        // 1. Convert an Instant – expect epoch‑nanos as a BigInteger
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789L); // 2020‑09‑13T12:26:40.123456789Z
        // InstantConversions.toBigInteger returns the total number of nanoseconds since the epoch.
        BigInteger expectedFromInstant = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger actualFromInstant = InstantConversions.toBigInteger(instant, converter);
        assertEquals("Instant should be converted to epoch‑nanos BigInteger",
                expectedFromInstant, actualFromInstant);

        // 2. Convert a Long – expect the same numeric value as a BigInteger
        Long longValue = 9_876_543_210L;
        BigInteger expectedFromLong = BigInteger.valueOf(longValue);
        BigInteger actualFromLong = InstantConversions.toBigInteger(longValue, converter);
        assertEquals("Long should be converted to identical BigInteger",
                expectedFromLong, actualFromLong);

        // 3. Convert a numeric String – expect the parsed value as a BigInteger
        String numericString = "12345678901234567890";
        BigInteger expectedFromString = new BigInteger(numericString);
        BigInteger actualFromString = InstantConversions.toBigInteger(numericString, converter);
        assertEquals("String containing a number should be parsed to BigInteger",
                expectedFromString, actualFromString);
    }
}
