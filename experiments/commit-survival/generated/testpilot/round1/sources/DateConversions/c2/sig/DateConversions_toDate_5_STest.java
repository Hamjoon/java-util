package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;

public class DateConversions_toDate_5_STest {

    @Test
    public void testToDate() {
        // Arrange
        Date now = new Date();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – when the source object is already a Date, it should be returned unchanged
        Date resultFromDate = DateConversions.toDate(now, mockConverter);
        assertSame("When source is a Date, the same instance must be returned", now, resultFromDate);
        // No conversion should have been attempted
        Mockito.verifyZeroInteractions(mockConverter);

        // Arrange – a non‑Date source (String) that the mock Converter will handle
        String dateString = "2023-01-01";
        Date expectedDate = new Date(1672531200000L); // 2023‑01‑01T00:00:00Z
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedDate);

        // Act – convert the String using DateConversions
        Date resultFromString = DateConversions.toDate(dateString, mockConverter);

        // Assert – the mock Converter must have been invoked and its result returned
        assertSame("Converter result must be returned for non‑Date input", expectedDate, resultFromString);
        Mockito.verify(mockConverter).convert(dateString, Date.class);
    }
}
