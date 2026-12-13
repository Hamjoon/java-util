package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toString(Object, Converter)}.
 */
public class LocalDateTimeConversions_toString_19_STest {

    @Test
    public void testToString() {
        // Arrange – a concrete LocalDateTime instance and a mock Converter
        LocalDateTime dateTime = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = Mockito.mock(Converter.class);

        // Stub the expected conversion call
        Mockito.when(mockConverter.convert(dateTime, String.class))
               .thenReturn("2023-01-01T12:34:56");

        // Act – invoke the method under test
        String result = LocalDateTimeConversions.toString(dateTime, mockConverter);

        // Assert – the returned string matches the stubbed value
        assertEquals("2023-01-01T12:34:56", result);

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateTime, String.class);

        // Additional sanity check: a null source should yield null without invoking the converter
        assertNull(LocalDateTimeConversions.toString(null, mockConverter));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
