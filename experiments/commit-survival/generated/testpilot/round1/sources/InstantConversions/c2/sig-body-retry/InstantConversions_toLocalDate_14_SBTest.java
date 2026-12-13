package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toLocalDate_14_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime that we will turn into an Instant
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10,
                                            12, 30, 45, 0,
                                            ZoneOffset.UTC);
        Instant expectedInstant = zdt.toInstant();
        LocalDate expectedDate = expectedInstant.atZone(ZoneOffset.UTC).toLocalDate();

        // Mock the Converter to return the expected Instant for any input
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(expectedInstant);

        // Act: invoke the method under test
        Object dummyInput = new Object(); // the actual value is irrelevant because of the mock
        LocalDate actualDate = InstantConversions.toLocalDate(dummyInput, mockConverter);

        // Assert: the returned LocalDate matches the date part of the mocked Instant
        assertEquals("The LocalDate should be extracted from the mocked Instant",
                     expectedDate, actualDate);

        // Verify that the converter was asked to convert the input to Instant
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(Instant.class));
    }
}
