package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;

public class NumberConversions_toYear_37_SBTest {

    @Test
    public void testToYear() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert for an Integer input
        Year resultFromInt = NumberConversions.toYear(Integer.valueOf(2021), mockConverter);
        assertEquals(Year.of(2021), resultFromInt);

        // Act & Assert for a Long input
        Year resultFromLong = NumberConversions.toYear(Long.valueOf(1999L), mockConverter);
        assertEquals(Year.of(1999), resultFromLong);

        // Act & Assert for a Double input (fractional part should be discarded by shortValue)
        Year resultFromDouble = NumberConversions.toYear(Double.valueOf(2021.99), mockConverter);
        assertEquals(Year.of(2021), resultFromDouble);

        // Act & Assert for a value that exceeds the short range (will wrap according to short conversion)
        // shortValue of 40000 is (short)40000 == -25536
        Year resultFromLarge = NumberConversions.toYear(Integer.valueOf(40000), mockConverter);
        assertEquals(Year.of((short)40000), resultFromLarge);
    }
}
