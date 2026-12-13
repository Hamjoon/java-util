package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toBigInteger_11_STest {

    @Test
    public void testToBigInteger() {
        // 1. Direct conversion of an Instant – should be handled without a Converter.
        Instant instant = Instant.ofEpochSecond(12_345L);
        BigInteger expectedFromInstant = BigInteger.valueOf(instant.getEpochSecond());
        BigInteger resultFromInstant = InstantConversions.toBigInteger(instant, null);
        assertEquals("Instant should be converted directly to its epoch‑second as BigInteger",
                     expectedFromInstant, resultFromInstant);

        // 2. Conversion of a numeric String – should use the Converter to handle the String.
        String numericString = "9876543210";
        BigInteger expectedFromString = new BigInteger(numericString);

        // Create a mock Converter that knows how to convert a String to BigInteger.
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(numericString, BigInteger.class)).thenReturn(expectedFromString);

        BigInteger resultFromString = InstantConversions.toBigInteger(numericString, mockConverter);
        assertEquals("String numeric value should be converted via Converter to BigInteger",
                     expectedFromString, resultFromString);
        // Verify that the mock Converter was actually invoked.
        verify(mockConverter, times(1)).convert(numericString, BigInteger.class);

        // 3. Conversion of an unsupported type – the Converter should be called and its result returned.
        Object unsupported = new Object();
        BigInteger fallbackResult = new BigInteger("42");
        when(mockConverter.convert(unsupported, BigInteger.class)).thenReturn(fallbackResult);

        BigInteger resultFromUnsupported = InstantConversions.toBigInteger(unsupported, mockConverter);
        assertSame("Converter's result should be returned for unsupported types",
                   fallbackResult, resultFromUnsupported);
        verify(mockConverter, times(1)).convert(unsupported, BigInteger.class);
    }
}
