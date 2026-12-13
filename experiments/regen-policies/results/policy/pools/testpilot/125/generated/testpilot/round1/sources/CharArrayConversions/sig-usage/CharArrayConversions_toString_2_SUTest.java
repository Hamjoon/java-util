package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toString_2_SUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter
        Converter mockConverter = mock(Converter.class);

        // 1) When the source is a char[] the method should return a new String
        //    and must NOT invoke the Converter at all.
        char[] chars = new char[] { 'J', 'U', 'N', 'I', 'T' };
        String fromChars = CharArrayConversions.toString(chars, mockConverter);
        assertEquals("JUNIT", fromChars);
        // No interaction with the mock for a char[] source
        verifyNoInteractions(mockConverter);

        // 2) When the source is NOT a char[] the method should delegate to the Converter.
        Integer number = 42;
        when(mockConverter.convert(number, String.class)).thenReturn("converted-number");
        String fromNumber = CharArrayConversions.toString(number, mockConverter);
        assertEquals("converted-number", fromNumber);
        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(number, String.class);

        // 3) Null handling – a null source should result in null and no converter call.
        reset(mockConverter); // clear previous interactions
        String fromNull = CharArrayConversions.toString(null, mockConverter);
        assertNull(fromNull);
        verifyNoInteractions(mockConverter);
    }
}
