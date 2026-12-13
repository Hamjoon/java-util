package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link CalendarConversions#toLocalDate(Object, Converter)}.
 */
public class CalendarConversions_toLocalDate_10_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter that always returns the same ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 15, 10, 20, 30, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        Object dummyInput = new Object(); // the actual value is irrelevant because of the mock
        LocalDate result = CalendarConversions.toLocalDate(dummyInput, mockConverter);

        // Assert – the LocalDate part of the ZonedDateTime is returned
        assertEquals(LocalDate.of(2023, 5, 15), result);

        // Verify that the converter was called exactly once with the supplied object and ZonedDateTime.class
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dummyInput, ZonedDateTime.class);
    }
}
