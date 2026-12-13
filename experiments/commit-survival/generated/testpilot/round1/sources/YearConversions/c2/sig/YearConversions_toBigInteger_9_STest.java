package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toBigInteger(Object, Converter)}.
 */
public class YearConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // 1. Direct conversion of a java.time.Year instance.
        Year year = Year.of(2021);
        BigInteger fromYear = YearConversions.toBigInteger(year, null);
        assertEquals("Year should be converted to its numeric value as BigInteger",
                BigInteger.valueOf(2021L), fromYear);

        // 2. Fallback conversion using a supplied Converter (mocked).
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "12345678901234567890";
        BigInteger expected = new BigInteger(numericString);

        // The YearConversions implementation is expected to delegate to the Converter
        // when the source object is not a Year.
        Mockito.when(mockConverter.convert(numericString, BigInteger.class)).thenReturn(expected);

        BigInteger fromString = YearConversions.toBigInteger(numericString, mockConverter);
        assertEquals("Converter should be used for non‑Year objects", expected, fromString);

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(numericString, BigInteger.class);
    }
}
