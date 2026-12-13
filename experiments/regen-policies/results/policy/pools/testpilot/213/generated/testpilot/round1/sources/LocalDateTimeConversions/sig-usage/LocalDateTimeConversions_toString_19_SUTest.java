package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toString_19_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter and a sample LocalDateTime
        Converter converter = mock(Converter.class);
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 12, 34, 56);

        // Stub the converter to return a known string when asked to convert the LocalDateTime to String
        when(converter.convert(dateTime, String.class)).thenReturn("2023-05-17T12:34:56");

        // Act: invoke the method under test
        String result = LocalDateTimeConversions.toString(dateTime, converter);

        // Assert: verify the conversion result and interaction with the mock
        assertEquals("2023-05-17T12:34:56", result);
        verify(converter, times(1)).convert(dateTime, String.class);

        // Additional check: passing a null source should yield null (no conversion attempted)
        assertNull(LocalDateTimeConversions.toString(null, converter));
    }
}
