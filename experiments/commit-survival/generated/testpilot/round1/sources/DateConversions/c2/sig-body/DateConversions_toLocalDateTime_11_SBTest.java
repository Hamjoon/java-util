package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

public class DateConversions_toLocalDateTime_11_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a dummy source object and the expected ZonedDateTime
        Object source = new Object();
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC")
        );
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();

        // Mock a Converter that returns the expected ZonedDateTime when asked to convert to ZonedDateTime
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq(source), eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        LocalDateTime actual = DateConversions.toLocalDateTime(source, mockConverter);

        // Assert – the result should be the LocalDateTime part of the ZonedDateTime we supplied
        assertEquals("The LocalDateTime returned should match the expected value", expectedLdt, actual);

        // Verify – the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(source), eq(ZonedDateTime.class));
    }
}
