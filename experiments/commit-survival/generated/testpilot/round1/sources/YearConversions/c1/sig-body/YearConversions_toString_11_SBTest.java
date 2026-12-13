package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;

public class YearConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange: a Year instance and a mock Converter (the method does not use the converter)
        Year year = Year.of(2023);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = YearConversions.toString(year, mockConverter);

        // Assert: the result should be the string representation of the Year
        assertEquals("2023", result);
    }
}
