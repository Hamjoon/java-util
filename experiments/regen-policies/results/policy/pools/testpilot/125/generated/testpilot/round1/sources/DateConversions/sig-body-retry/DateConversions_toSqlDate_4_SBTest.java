package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Date as UtilDate;   // alias to avoid name clash

import static org.junit.Assert.*;

public class DateConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange
        Object input = new Object();                     // the value to be converted
        long expectedMillis = 1_622_548_800_000L;         // a known epoch‑millis value
        UtilDate expectedUtilDate = new UtilDate(expectedMillis);

        // Create a mock Converter that pretends to convert any input to the expected values
        Converter converter = Mockito.mock(Converter.class);

        // DateConversions may first try to convert to java.util.Date, then fall back to Long/long.
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(UtilDate.class)))
               .thenReturn(expectedUtilDate);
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

        // Verify that the converter was actually invoked with the expected arguments
        Mockito.verify(converter, Mockito.atLeastOnce())
               .convert(Mockito.eq(input), Mockito.any(Class.class));
    }
}
