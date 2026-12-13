package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Year;

public class YearConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that will be used for the fallback path
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(BigInteger.TEN);

        // 1. null input should throw NullPointerException (YearConversions does not accept null)
        assertThrows(NullPointerException.class,
                () -> YearConversions.toBigInteger(null, mockConverter));

        // 2. Numeric input (Integer) should be converted to a BigInteger with the same value
        assertEquals(BigInteger.valueOf(42),
                YearConversions.toBigInteger(Integer.valueOf(42), mockConverter));

        // 3. String input that represents a number should be parsed as a BigInteger
        assertEquals(new BigInteger("12345678901234567890"),
                YearConversions.toBigInteger("12345678901234567890", mockConverter));

        // 4. java.time.Year should be converted to its int value as a BigInteger
        Year year = Year.of(1999);
        assertEquals(BigInteger.valueOf(1999),
                YearConversions.toBigInteger(year, mockConverter));

        // 5. Unsupported type – the method should delegate to the supplied Converter
        Object unknown = new Object();
        assertEquals(BigInteger.TEN,
                YearConversions.toBigInteger(unknown, mockConverter));
        // Verify that the mock was indeed invoked for the fallback conversion
        Mockito.verify(mockConverter).convert(unknown, BigInteger.class);
    }
}
