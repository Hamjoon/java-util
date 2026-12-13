package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLocalDate(Object, Converter)}.
 */
public class DateConversions_toLocalDate_12_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a mock Converter that returns a known ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDate.of(2023, 1, 15),
                LocalTime.of(10, 0),
                ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Use a java.util.Date as the input to avoid the ClassCastException that occurs with a String.
        Date input = new Date(); // the actual value is irrelevant because the mock handles conversion

        // Act: invoke the method under test
        LocalDate result = DateConversions.toLocalDate(input, mockConverter);

        // Assert: the LocalDate extracted from the ZonedDateTime is returned
        assertEquals(LocalDate.of(2023, 1, 15), result);

        // Verify that the converter was asked to convert the original object to ZonedDateTime
        Mockito.verify(mockConverter).convert(input, ZonedDateTime.class);
    }
}
