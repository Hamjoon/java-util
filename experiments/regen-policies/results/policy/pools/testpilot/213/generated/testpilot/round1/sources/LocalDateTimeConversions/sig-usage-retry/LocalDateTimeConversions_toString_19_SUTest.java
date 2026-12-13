package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toString_19_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (it will not be used by the method) and a sample LocalDateTime
        Converter converter = mock(Converter.class);
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 12, 34, 56);

        // Act: invoke the method under test
        String result = LocalDateTimeConversions.toString(dateTime, converter);

        // Assert: the method should simply return the LocalDateTime's default string representation
        assertEquals("2023-05-17T12:34:56", result);

        // Verify that the converter was never called (the implementation does not delegate to it)
        verifyNoInteractions(converter);

        // Additional check: passing a null source should yield null (no conversion attempted)
        assertNull(LocalDateTimeConversions.toString(null, converter));
    }
}
