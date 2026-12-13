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
        /* --------------------------------------------------------------
         * 1. Integer input – the method expects a Year, so we must supply
         *    a Converter that can turn the Integer into a Year instance.
         * -------------------------------------------------------------- */
        Converter intConverter = Mockito.mock(Converter.class);
        Mockito.when(intConverter.convert(2021, Year.class)).thenReturn(Year.of(2021));

        BigDecimal fromInt = YearConversions.toBigDecimal(2021, intConverter);
        assertEquals(BigDecimal.valueOf(2021), fromInt);
        Mockito.verify(intConverter, Mockito.times(1)).convert(2021, Year.class);

        /* --------------------------------------------------------------
         * 2. String input – again we need a Converter that produces a Year.
         * -------------------------------------------------------------- */
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert("1999", Year.class)).thenReturn(Year.of(1999));

        BigDecimal fromString = YearConversions.toBigDecimal("1999", stringConverter);
        assertEquals(BigDecimal.valueOf(1999), fromString);
        Mockito.verify(stringConverter, Mockito.times(1)).convert("1999", Year.class);

        /* --------------------------------------------------------------
         * 3. Direct Year instance – no Converter required.
         * -------------------------------------------------------------- */
        BigDecimal fromYear = YearConversions.toBigDecimal(Year.of(2000), null);
        assertEquals(BigDecimal.valueOf(2000), fromYear);

        /* --------------------------------------------------------------
         * 4. Mocked Converter used in the normal conversion path.
         *    Here we simulate the converter turning the String "42"
         *    into a Year (via any intermediate steps the real implementation
         *    might use). The test verifies that the mock is consulted.
         * -------------------------------------------------------------- */
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("42", Year.class)).thenReturn(Year.of(42));

        BigDecimal fromMock = YearConversions.toBigDecimal("42", mockConverter);
        assertEquals(BigDecimal.valueOf(42), fromMock);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("42", Year.class);
    }
}
