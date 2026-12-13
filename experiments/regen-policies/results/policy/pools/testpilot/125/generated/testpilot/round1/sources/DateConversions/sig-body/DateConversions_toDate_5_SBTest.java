package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;

public class DateConversions_toDate_5_SBTest {

    @Test
    public void testToDate() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        String input = "12345";
        long expectedMillis = 12_345L;

        // The DateConversions.toDate implementation eventually calls
        // converter.convert(input, Long.class) via its internal toLong method.
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act
        Date result = DateConversions.toDate(input, converter);

        // Assert
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the long value supplied by the converter",
                     expectedMillis, result.getTime());
    }
}
