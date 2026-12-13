package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;

import static org.junit.Assert.*;

public class DateConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange
        Object input = new Object();                     // the value to be converted
        long expectedMillis = 1_622_548_800_000L;         // a known epoch‑millis value

        // Create a mock Converter that pretends to convert any input to the expected long value
        Converter converter = Mockito.mock(Converter.class);
        // The DateConversions implementation may request conversion to either Long.class or long.class.
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(long.class)))
               .thenReturn(expectedMillis);

        // Act
        Date sqlDate = DateConversions.toSqlDate(input, converter);

        // Assert
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The sqlDate should contain the expected epoch milliseconds",
                     expectedMillis, sqlDate.getTime());

        // Verify that the converter was actually invoked (at least once) with the expected arguments
        Mockito.verify(converter, Mockito.atLeastOnce())
               .convert(Mockito.eq(input), Mockito.any(Class.class));
    }
}
