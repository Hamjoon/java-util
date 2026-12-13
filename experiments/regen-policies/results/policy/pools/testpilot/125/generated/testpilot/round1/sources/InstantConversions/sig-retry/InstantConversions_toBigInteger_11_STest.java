package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toBigInteger(Object, Converter)}.
 */
public class InstantConversions_toBigInteger_11_STest {

    @Test
    public void testToBigInteger() {
        // 1. Direct conversion of an Instant to its epoch‑nanosecond value as a BigInteger.
        // InstantConversions.toBigInteger returns the number of nanoseconds since the epoch.
        Instant instant = Instant.ofEpochSecond(42L);
        BigInteger resultFromInstant = InstantConversions.toBigInteger(instant, null);
        assertNotNull("Result should not be null for a valid Instant", resultFromInstant);
        BigInteger expectedFromInstant = BigInteger.valueOf(42L).multiply(BigInteger.valueOf(1_000_000_000L));
        assertEquals("Instant epoch nanoseconds should be converted to BigInteger",
                expectedFromInstant, resultFromInstant);

        // 2. Conversion of a String via a mocked Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "12345678901234567890";
        BigInteger expectedBigInt = new BigInteger(numericString);
        // The Converter contract in Cedar is: <T> T convert(Object from, Class<T> toClass)
        Mockito.when(mockConverter.convert(numericString, BigInteger.class)).thenReturn(expectedBigInt);

        BigInteger resultFromString = InstantConversions.toBigInteger(numericString, mockConverter);
        assertNotNull("Result should not be null when Converter supplies a value", resultFromString);
        assertEquals("String should be converted to the expected BigInteger via the Converter",
                expectedBigInt, resultFromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(numericString, BigInteger.class);

        // 3. Null handling – the method should return null when the input is null.
        assertNull("Null input should yield null output", InstantConversions.toBigInteger(null, null));

        // 4. Passing a Number directly – should be converted without using the Converter.
        Long longValue = 9876543210L;
        BigInteger resultFromLong = InstantConversions.toBigInteger(longValue, mockConverter);
        assertThat("Long should be converted to a matching BigInteger",
                resultFromLong, is(BigInteger.valueOf(longValue)));
        // Ensure the mock Converter was not invoked for a direct Number conversion.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
