package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class YearConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Scenario 1: direct Year instance – converter should not be used.
        Year directYear = Year.of(1999);
        Converter directConverter = Mockito.mock(Converter.class);
        String directResult = YearConversions.toString(directYear, directConverter);
        assertEquals("1999", directResult);
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(directConverter);

        // Scenario 2: non‑Year input – converter should be invoked to produce a Year.
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "2020";
        Year convertedYear = Year.of(2020);
        Mockito.when(mockConverter.convert(input, Year.class)).thenReturn(convertedYear);

        String convertedResult = YearConversions.toString(input, mockConverter);
        assertEquals("2020", convertedResult);
        Mockito.verify(mockConverter).convert(input, Year.class);
    }
}
