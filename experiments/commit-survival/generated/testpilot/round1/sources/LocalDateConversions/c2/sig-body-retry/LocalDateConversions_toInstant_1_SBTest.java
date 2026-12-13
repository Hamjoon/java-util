package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a dummy source object that is a LocalDate and a known ZonedDateTime
        LocalDate source = LocalDate.of(2023, 5, 17);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneId.of("UTC"));
        Instant expectedInstant = expectedZdt.toInstant();

        // Mock a Converter that will be asked to convert the source LocalDate to ZonedDateTime
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(source, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act: invoke the method under test
        Instant actualInstant = LocalDateConversions.toInstant(source, mockConverter);

        // Assert: the returned Instant matches the one derived from the mocked ZonedDateTime
        assertEquals("Instant should be derived from the ZonedDateTime supplied by the Converter",
                     expectedInstant, actualInstant);

        // Verify that the converter was used exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(source, ZonedDateTime.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
