package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ClassConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that returns a predictable String
        Converter mockConverter = Mockito.mock(Converter.class);
        when(mockConverter.convert("hello", String.class)).thenReturn("converted:hello");
        when(mockConverter.convert(null, String.class)).thenReturn("null");

        // Act – invoke the method under test with a normal value and with null
        String resultNonNull = ClassConversions.toString("hello", mockConverter);
        String resultNull    = ClassConversions.toString(null, mockConverter);

        // Assert – verify the returned strings match the mock's behaviour
        assertEquals("converted:hello", resultNonNull);
        assertEquals("null", resultNull);

        // Verify – ensure the Converter was called exactly as expected
        verify(mockConverter).convert("hello", String.class);
        verify(mockConverter).convert(null, String.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
