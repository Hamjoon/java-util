package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that knows how to turn the String "123" into a Long
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);

        // Act – convert a String using the mock converter
        AtomicLong fromString = DateConversions.toAtomicLong("123", mockConverter);
        // Assert – the AtomicLong contains the expected value
        assertEquals(123L, fromString.get());

        // Act – convert a java.util.Date (should use the built‑in conversion, not the mock)
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        AtomicLong fromDate = DateConversions.toAtomicLong(date, mockConverter);
        // Assert – the AtomicLong contains the epoch milliseconds of the Date
        assertEquals(date.getTime(), fromDate.get());

        // Verify – the mock converter was only invoked for the String case
        Mockito.verify(mockConverter).convert("123", Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
