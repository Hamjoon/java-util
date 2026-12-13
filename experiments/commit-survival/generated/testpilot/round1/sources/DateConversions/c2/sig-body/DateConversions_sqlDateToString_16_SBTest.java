package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Date as UtilDate;

import static org.junit.Assert.*;

public class DateConversions_sqlDateToString_16_SBTest {

    @Test
    public void testSqlDateToString() {
        // Arrange: a known java.sql.Date value
        long epochMillis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Date sqlDate = new Date(epochMillis);

        // Mock a Converter that simply returns a fixed string for any conversion to String
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("mocked-string");

        // Act: invoke the method under test
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);

        // Assert: the result is the string supplied by the mock
        assertEquals("mocked-string", result);

        // Verify that the Converter was called with a java.util.Date having the same epoch millis
        ArgumentCaptor<Object> argCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockConverter).convert(argCaptor.capture(), Mockito.eq(String.class));
        Object captured = argCaptor.getValue();
        assertTrue("Converter should receive a java.util.Date", captured instanceof UtilDate);
        assertEquals("The java.util.Date passed to the converter must have the same time as the sqlDate",
                     epochMillis, ((UtilDate) captured).getTime());
    }
}
