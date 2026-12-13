package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ZonedDateTimeConversions_toString_18_SUTest {

    @Test
    public void testToString() {
        // Arrange – a concrete ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));

        // Mock a Converter that simply returns a known string for the given ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(zdt, String.class)).thenReturn("2023-05-10T15:30:45Z");

        // Act – invoke the method under test with a non‑null value
        String result = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert – the returned string matches the mock's response
        assertEquals("2023-05-10T15:30:45Z", result);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(zdt, String.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // Act – invoke the method under test with a null value
        String nullResult = ZonedDateTimeConversions.toString(null, mockConverter);

        // Assert – a null input should yield a null result (no conversion attempted)
        assertNull(nullResult);
    }
}
