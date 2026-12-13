package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.sql.Timestamp;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toTimestamp_8_STest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a dummy source object and a mock Converter
        Object dummySource = new Object();
        Converter mockConverter = mock(Converter.class);
        Timestamp expectedTimestamp = new Timestamp(123456789L);

        // Define the mock behavior: when asked to convert the dummy source to Timestamp,
        // it should return the expectedTimestamp.
        when(mockConverter.convert(dummySource, Timestamp.class)).thenReturn(expectedTimestamp);

        // Act: invoke the method under test
        Timestamp actual = LocalDateConversions.toTimestamp(dummySource, mockConverter);

        // Assert: the result should be the timestamp supplied by the mock converter
        assertEquals("The returned Timestamp should be the one provided by the mock Converter",
                     expectedTimestamp, actual);

        // Verify: the mock converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(dummySource, Timestamp.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
