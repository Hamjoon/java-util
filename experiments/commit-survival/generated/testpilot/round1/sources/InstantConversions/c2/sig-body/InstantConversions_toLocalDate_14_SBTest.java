package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toLocalDate_14_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime that the mock Converter will return
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 10,
                                                    12, 30, 45, 0,
                                                    ZoneOffset.UTC);
        LocalDate expectedDate = expectedZdt.toLocalDate();

        // Mock the Converter to return the expected ZonedDateTime for any input
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(expectedZdt);

        // Act: invoke the method under test
        Object dummyInput = new Object(); // the actual value is irrelevant because of the mock
        LocalDate actualDate = InstantConversions.toLocalDate(dummyInput, mockConverter);

        // Assert: the returned LocalDate matches the date part of the mocked ZonedDateTime
        assertEquals("The LocalDate should be extracted from the mocked ZonedDateTime",
                     expectedDate, actualDate);

        // Verify that the converter was asked to convert the input to ZonedDateTime
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(ZonedDateTime.class));
    }
}
