package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toYear(Object, Converter)}.
 */
public class NumberConversions_toYear_39_STest {

    @Test
    public void testToYear() {
        // 1. Passing a Year instance should be returned unchanged via the supplied Converter.
        Year direct = Year.of(1999);
        Converter yearConverter = Mockito.mock(Converter.class);
        Mockito.when(yearConverter.convert(direct, Year.class)).thenReturn(direct);
        Year resultFromYear = NumberConversions.toYear(direct, yearConverter);
        assertSame("Direct Year should be returned unchanged via the converter", direct, resultFromYear);
        Mockito.verify(yearConverter).convert(direct, Year.class);

        // 2. Integer values should be converted to a Year.
        Year fromInt = NumberConversions.toYear(Integer.valueOf(2020), null);
        assertEquals("Integer 2020 should become Year.of(2020)", Year.of(2020), fromInt);

        // 3. String values that represent a year should be converted.
        Year fromString = NumberConversions.toYear("2021", null);
        assertEquals("String \"2021\" should become Year.of(2021)", Year.of(2021), fromString);

        // 4. For an unsupported type the supplied Converter should be invoked.
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Year expected = Year.of(2022);
        Mockito.when(mockConverter.convert(unknown, Year.class)).thenReturn(expected);

        Year fromConverter = NumberConversions.toYear(unknown, mockConverter);
        assertSame("Converter result should be returned directly", expected, fromConverter);
        Mockito.verify(mockConverter).convert(unknown, Year.class);
    }
}
