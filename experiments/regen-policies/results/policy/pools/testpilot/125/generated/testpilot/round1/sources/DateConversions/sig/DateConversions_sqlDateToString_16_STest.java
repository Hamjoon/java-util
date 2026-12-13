package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;

/**
 * Tests for {@link DateConversions#sqlDateToString(Object, Converter)}.
 */
public class DateConversions_sqlDateToString_16_STest {

    @Test
    public void testSqlDateToString() {
        // Arrange – a known java.sql.Date instance
        Date sqlDate = new Date(0L); // 1970‑01‑01 00:00:00 GMT

        // Arrange – a mock Converter that returns a predictable String
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(sqlDate, String.class)).thenReturn("1970-01-01");

        // Act – invoke the method under test
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);

        // Assert – the returned string matches the mock's response
        assertEquals("1970-01-01", result);

        // Verify – the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sqlDate, String.class);

        // Additional sanity check – null input should yield null without invoking the converter
        assertNull(DateConversions.sqlDateToString(null, mockConverter));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
