package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class InstantConversions_toLocalDate_14_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known Instant that represents 2023‑05‑15 at 10:20:30 UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDate.of(2023, 5, 15),
                LocalTime.of(10, 20, 30),
                ZoneOffset.UTC);
        Instant expectedInstant = zdt.toInstant();

        // Create a mock Converter
        Converter mockConverter = mock(Converter.class);

        // Stub the convert method so that a request to convert to Instant returns our known value
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(expectedInstant);

        // Act: invoke the method under test
        LocalDate result = InstantConversions.toLocalDate("any input", mockConverter);

        // Assert: the result should be the LocalDate part of the stubbed Instant
        assertNotNull("Resulting LocalDate should not be null", result);
        assertEquals("LocalDate should match the date component of the stubbed Instant",
                     LocalDate.of(2023, 5, 15), result);

        // Verify that the mock Converter was used exactly once for the conversion to Instant
        verify(mockConverter, times(1)).convert(any(), eq(Instant.class));
    }
}
