package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Date;
import java.util.Date as UtilDate;   // alias to avoid name clash
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DateConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a mock Converter that will return a known java.util.Date value
        Converter converter = Mockito.mock(Converter.class);
        Object input = "any input object";
        long expectedMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        UtilDate expectedUtilDate = new UtilDate(expectedMillis);

        // Stub the converter to return the expected java.util.Date when asked to convert to java.util.Date.class
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(java.util.Date.class)))
               .thenReturn(expectedUtilDate);

        // Act: invoke the method under test
        Date sqlDate = DateConversions.toSqlDate(input, converter);

        // Assert: the returned java.sql.Date must contain the expected milliseconds
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("java.sql.Date should wrap the expected epoch milliseconds",
                     expectedMillis, sqlDate.getTime());

        // Verify that the converter was used exactly once with the correct arguments
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.eq(input), Mockito.eq(java.util.Date.class));
    }
}
