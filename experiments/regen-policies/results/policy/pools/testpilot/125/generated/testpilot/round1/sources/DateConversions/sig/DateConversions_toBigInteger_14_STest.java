package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toBigInteger(Object, Converter)}.
 */
public class DateConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known point in time
        long epochMillis = 1622548800000L; // 2021-06-01T12:00:00Z
        Date date = new Date(epochMillis);

        // A mock Converter – the conversion should not delegate to it for a Date
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: perform the conversion
        BigInteger result = DateConversions.toBigInteger(date, mockConverter);

        // Assert: the result must be the epoch milliseconds as a BigInteger
        assertEquals(BigInteger.valueOf(epochMillis), result);

        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
