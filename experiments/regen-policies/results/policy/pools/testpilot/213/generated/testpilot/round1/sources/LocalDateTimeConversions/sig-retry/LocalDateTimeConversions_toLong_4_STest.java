package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // Arrange: create a mock Converter that will return a known long value
        Converter mockConverter = mock(Converter.class);
        LocalDateTime input = LocalDateTime.of(2020, 1, 1, 0, 0, 0);
        long expected = 1_577_836_800_000L; // epoch milli for 2020‑01‑01T00:00:00Z

        // The toLong method is expected to ask the converter to convert the input to Long
        when(mockConverter.convert(eq(input), eq(Long.class))).thenReturn(expected);

        // Act: invoke the method under test
        long actual = LocalDateTimeConversions.toLong(input, mockConverter);

        // Assert: the returned value matches the stubbed value
        assertEquals("The converted long value should match the mock's return value", expected, actual);

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(input), eq(Long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
