package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.Date;

public class TimestampConversions_toBigInteger_3_STest {

    @Test
    public void testToBigInteger() {
        // Direct conversion from a java.util.Date – should return the epoch milliseconds as a BigInteger
        Date date = new Date(123456789L);
        BigInteger fromDate = TimestampConversions.toBigInteger(date, null);
        assertEquals(BigInteger.valueOf(123456789L), fromDate);

        // Conversion of a String that the Converter can handle – the method should delegate to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "42";
        BigInteger expected = new BigInteger("42");
        Mockito.when(mockConverter.convert(source, BigInteger.class)).thenReturn(expected);

        BigInteger fromString = TimestampConversions.toBigInteger(source, mockConverter);
        assertEquals(expected, fromString);
        Mockito.verify(mockConverter).convert(source, BigInteger.class);
    }
}
