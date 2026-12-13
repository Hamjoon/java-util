package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toDate_5_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter that returns a known Date instance
        Converter converter = Mockito.mock(Converter.class);
        long expectedMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date expectedDate = new Date(expectedMillis);
        Object input = "any input that the converter can handle";

        // The DateConversions.toDate method asks the converter to convert the input to a Date.
        // We stub that call to return the expected Date.
        Mockito.when(converter.convert(Mockito.eq(input), Mockito.eq(Date.class)))
               .thenReturn(expectedDate);

        // Act: invoke the method under test
        Date result = DateConversions.toDate(input, converter);

        // Assert: the returned Date should be the one supplied by the mock
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be the one returned by the converter",
                     expectedDate, result);

        // Verify that the converter was asked to convert the input to a Date
        Mockito.verify(converter).convert(input, Date.class);
    }
}
