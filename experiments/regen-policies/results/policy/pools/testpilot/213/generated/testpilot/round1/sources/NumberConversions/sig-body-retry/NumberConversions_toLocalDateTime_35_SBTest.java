package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link NumberConversions#toLocalDateTime(Object, Converter)}.
 */
public class NumberConversions_toLocalDateTime_35_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a dummy source object that is a Number (required by the implementation)
        // and a mock Converter that will return a known ZonedDateTime.
        Number source = 123L;   // the actual numeric value is irrelevant – the mock will handle it
        ZonedDateTime expectedZoned = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 45, 0,        // hour, minute, second, nano
                ZoneId.of("Europe/Paris")
        );

        // Create and program the mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, ZonedDateTime.class))
               .thenReturn(expectedZoned);

        // Act: invoke the method under test
        LocalDateTime actual = NumberConversions.toLocalDateTime(source, mockConverter);

        // Assert: the result should be the LocalDateTime part of the ZonedDateTime supplied by the mock
        assertEquals("The LocalDateTime should match the one extracted from the mocked ZonedDateTime",
                     expectedZoned.toLocalDateTime(),
                     actual);
    }
}
