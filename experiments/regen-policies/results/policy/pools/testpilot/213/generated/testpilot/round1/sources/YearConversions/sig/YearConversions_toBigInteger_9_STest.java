package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Year;
import org.mockito.Mockito;

public class YearConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // null input should return null (no converter needed)
        assertNull(YearConversions.toBigInteger(null, null));

        // Integer should be converted to a BigInteger with the same value
        assertEquals(BigInteger.valueOf(42), YearConversions.toBigInteger(42, null));

        // String representing a large number should be parsed correctly
        String bigNumber = "123456789012345678901234567890";
        assertEquals(new BigInteger(bigNumber), YearConversions.toBigInteger(bigNumber, null));

        // java.time.Year should be converted to its numeric value as a BigInteger
        Year year = Year.of(2023);
        assertEquals(BigInteger.valueOf(2023), YearConversions.toBigInteger(year, null));

        // When the type is not directly supported, the provided Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        BigInteger fallbackResult = BigInteger.TEN;
        Mockito.when(mockConverter.convert(unknown, BigInteger.class)).thenReturn(fallbackResult);

        assertEquals(fallbackResult, YearConversions.toBigInteger(unknown, mockConverter));
        Mockito.verify(mockConverter).convert(unknown, BigInteger.class);
    }
}
