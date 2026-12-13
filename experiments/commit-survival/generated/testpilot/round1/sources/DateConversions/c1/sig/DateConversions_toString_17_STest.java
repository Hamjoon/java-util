package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Date;

/**
 * Tests for {@link DateConversions#toString(Object, Converter)}.
 */
public class DateConversions_toString_17_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that will be asked to convert a Date to a String
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        Date now = new Date();
        when(mockConverter.convert(now, String.class)).thenReturn("mocked-date-string");

        // Act – convert a Date object
        String resultFromDate = DateConversions.toString(now, mockConverter);

        // Assert – the mock was used and the expected string was returned
        assertEquals("mocked-date-string", resultFromDate);
        verify(mockConverter, times(1)).convert(now, String.class);

        // Act – convert a String object (should bypass the converter)
        String original = "already-a-string";
        String resultFromString = DateConversions.toString(original, mockConverter);

        // Assert – the same string is returned and the converter is not invoked again
        assertSame("Converter should not be called for String inputs", original, resultFromString);
        // No additional interactions beyond the one already verified
        verifyNoMoreInteractions(mockConverter);
    }
}
