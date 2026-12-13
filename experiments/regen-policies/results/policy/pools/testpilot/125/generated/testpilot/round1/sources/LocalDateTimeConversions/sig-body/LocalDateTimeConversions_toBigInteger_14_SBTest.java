package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known epoch‑millisecond value and a mock Converter (no behaviour needed)
        long epochMilli = 1_622_548_800_123L; // 2021‑06‑01T12:00:00.123Z
        Converter converter = org.mockito.Mockito.mock(Converter.class);

        // Act – invoke the method under test
        BigInteger result = LocalDateTimeConversions.toBigInteger(epochMilli, converter);

        // Expected – the same conversion performed via the Instant pathway
        Instant instant = Instant.ofEpochMilli(epochMilli);
        BigInteger expected = InstantConversions.toBigInteger(instant, converter);

        // Assert – the two results must be identical
        assertEquals("LocalDateTimeConversions.toBigInteger should delegate to InstantConversions",
                     expected, result);
    }
}
