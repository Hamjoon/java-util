package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Year;

import static org.junit.Assert.*;

public class YearConversions_toBigDecimal_10_SBTest {

    @Test
    public void testToBigDecimal() {
        // 1. Direct numeric input – no converter needed
        BigDecimal fromInt = YearConversions.toBigDecimal(2021, null);
        assertEquals(BigDecimal.valueOf(2021), fromInt);

        // 2. String that can be parsed as an int – no converter needed
        BigDecimal fromString = YearConversions.toBigDecimal("1999", null);
        assertEquals(BigDecimal.valueOf(1999), fromString);

        // 3. java.time.Year instance – no converter needed
        BigDecimal fromYear = YearConversions.toBigDecimal(Year.of(2000), null);
        assertEquals(BigDecimal.valueOf(2000), fromYear);

        // 4. Using a mocked Converter – the mock should be consulted
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning the input "42" into the integer 42
        Mockito.when(mockConverter.convert("42", Integer.class)).thenReturn(42);
        BigDecimal fromMock = YearConversions.toBigDecimal("42", mockConverter);
        assertEquals(BigDecimal.valueOf(42), fromMock);

        // Verify that the mock was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("42", Integer.class);
    }
}
