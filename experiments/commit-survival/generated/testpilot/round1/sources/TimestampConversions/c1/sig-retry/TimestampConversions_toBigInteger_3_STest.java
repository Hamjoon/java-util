package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 */
public class TimestampConversions_toBigInteger_3_STest {

    @Test
    public void testToBigInteger() {
        // 1. Convert a java.util.Date (or any subclass such as java.sql.Timestamp)
        Date date = new Date(123_456_789L);
        BigInteger fromDate = TimestampConversions.toBigInteger(date, null);
        assertEquals(BigInteger.valueOf(123_456_789L), fromDate);

        // 2. Convert a Number (Long)
        Long longValue = 987_654_321L;
        BigInteger fromLong = TimestampConversions.toBigInteger(longValue, null);
        assertEquals(BigInteger.valueOf(987_654_321L), fromLong);

        // 3. When the source object is of an unsupported type, the method should delegate
        //    to the supplied Converter. We mock the Converter to return a known BigInteger.
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expected = new BigInteger("555");

        // Correct argument order: source object first, target class second
        Mockito.when(mockConverter.convert(unknown, BigInteger.class)).thenReturn(expected);

        BigInteger fromUnknown = TimestampConversions.toBigInteger(unknown, mockConverter);
        assertSame("Should return the value supplied by the mock Converter", expected, fromUnknown);

        // Verify that the mock was called with the same arguments
        Mockito.verify(mockConverter).convert(unknown, BigInteger.class);
    }
}
