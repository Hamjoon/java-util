package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Year;

public class NumberConversions_toYear_37_STest {

    @Test
    public void testToYear() {
        // 1. Passing a Year instance should return the same instance.
        Year year2020 = Year.of(2020);
        assertSame("Year instance should be returned unchanged", year2020,
                NumberConversions.toYear(year2020, null));

        // 2. Passing an Integer should be converted to a Year.
        Year fromInt = NumberConversions.toYear(Integer.valueOf(1995), null);
        assertEquals("Integer 1995 should become Year.of(1995)", Year.of(1995), fromInt);

        // 3. Passing a String should be delegated to the Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("2001", Year.class)).thenReturn(Year.of(2001));

        Year fromString = NumberConversions.toYear("2001", mockConverter);
        assertEquals("String \"2001\" should be converted via Converter to Year.of(2001)",
                Year.of(2001), fromString);
        Mockito.verify(mockConverter).convert("2001", Year.class);

        // 4. Passing an unknown type should also be delegated to the Converter.
        Object customObj = new Object();
        Year customYear = Year.of(1988);
        Mockito.when(mockConverter.convert(customObj, Year.class)).thenReturn(customYear);

        Year fromCustom = NumberConversions.toYear(customObj, mockConverter);
        assertEquals("Custom object should be converted via Converter to Year.of(1988)",
                customYear, fromCustom);
        Mockito.verify(mockConverter).convert(customObj, Year.class);
    }
}
