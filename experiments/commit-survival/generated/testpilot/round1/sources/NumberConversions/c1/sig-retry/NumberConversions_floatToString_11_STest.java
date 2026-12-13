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
        // Arrange: create a mock Converter (the implementation of NumberConversions does not use it)
        Converter mockConverter = mock(Converter.class);
        Float input = 3.14f;
        String expected = Float.toString(input);   // the real implementation simply calls Float.toString

        // Act: invoke the method under test
        String result = NumberConversions.floatToString(input, mockConverter);

        // Assert: the result should be the string representation of the float value
        assertEquals(expected, result);

        // Verify that the converter was never used (the current implementation ignores it)
        verify(mockConverter, never()).convert(any(), any());
    }
}
