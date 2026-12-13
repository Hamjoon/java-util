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
        // Direct conversion from an Integer
        Year fromInt = NumberConversions.toYear(2022, null);
        assertEquals(Year.of(2022), fromInt);

        // Direct conversion from a String (parses the numeric value)
        Year fromString = NumberConversions.toYear("2023", null);
        assertEquals(Year.of(2023), fromString);

        // When the source object is already a Year, the same instance should be returned
        Year original = Year.of(2024);
        Year fromYear = NumberConversions.toYear(original, null);
        assertSame(original, fromYear);

        // Using a mock Converter to handle a custom conversion path
        Converter mockConverter = Mockito.mock(Converter.class);
        String customInput = "1999";
        Year expected = Year.of(1999);
        Mockito.when(mockConverter.convert(customInput, Year.class)).thenReturn(expected);

        Year fromCustom = NumberConversions.toYear(customInput, mockConverter);
        assertEquals(expected, fromCustom);
        Mockito.verify(mockConverter).convert(customInput, Year.class);
    }
}
