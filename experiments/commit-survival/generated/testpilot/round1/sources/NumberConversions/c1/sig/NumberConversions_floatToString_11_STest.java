package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class NumberConversions_floatToString_11_STest {

    @Test
    public void testFloatToString() {
        // Arrange: create a mock Converter and define its behaviour
        Converter mockConverter = mock(Converter.class);
        Float input = 3.14f;
        String expected = "mocked-float-string";

        // The NumberConversions.floatToString method is expected to call
        // converter.convert(value, String.class). Stub that call.
        when(mockConverter.convert(eq(input), eq(String.class))).thenReturn(expected);

        // Act: invoke the method under test
        String result = NumberConversions.floatToString(input, mockConverter);

        // Assert: the result should be the stubbed value
        assertEquals(expected, result);

        // Verify that the converter was used exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(input), eq(String.class));
    }
}
