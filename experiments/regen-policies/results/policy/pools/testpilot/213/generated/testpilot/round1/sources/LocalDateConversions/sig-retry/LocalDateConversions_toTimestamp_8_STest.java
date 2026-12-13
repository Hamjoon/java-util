package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.LocalDate;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toTimestamp_8_STest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a valid LocalDate source and a mock Converter
        LocalDate sourceDate = LocalDate.of(2020, 5, 15);
        Converter mockConverter = mock(Converter.class);
        Timestamp expectedTimestamp = new Timestamp(123456789L);

        // Define the mock behavior: when asked to convert the LocalDate to Timestamp,
        // it should return the expectedTimestamp.
        when(mockConverter.convert(sourceDate, Timestamp.class)).thenReturn(expectedTimestamp);

        // Act: invoke the method under test
        Timestamp actual = LocalDateConversions.toTimestamp(sourceDate, mockConverter);

        // Assert: the result should be the timestamp supplied by the mock converter
        assertEquals("The returned Timestamp should be the one provided by the mock Converter",
                     expectedTimestamp, actual);

        // Verify: the mock converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(sourceDate, Timestamp.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
