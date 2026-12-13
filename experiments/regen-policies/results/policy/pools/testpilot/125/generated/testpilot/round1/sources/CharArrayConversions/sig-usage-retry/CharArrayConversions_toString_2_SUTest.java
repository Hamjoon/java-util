package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharArrayConversions_toString_2_SUTest {

    @Test
    public void testToString_WithCharArray_ReturnsStringAndDoesNotUseConverter() {
        // Arrange – a mock Converter (should not be used for char[] sources)
        Converter mockConverter = mock(Converter.class);

        // Act – convert a char array
        char[] chars = new char[] { 'J', 'U', 'N', 'I', 'T' };
        String result = CharArrayConversions.toString(chars, mockConverter);

        // Assert – the conversion is correct and the converter was never touched
        assertEquals("JUNIT", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToString_WithNull_ReturnsNullAndDoesNotUseConverter() {
        // Arrange – a mock Converter (should not be used for null sources)
        Converter mockConverter = mock(Converter.class);

        // Act – convert a null source
        String result = CharArrayConversions.toString(null, mockConverter);

        // Assert – null is returned and the converter was never touched
        assertNull(result);
        verifyNoInteractions(mockConverter);
    }
}
