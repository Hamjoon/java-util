package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toInt_4_SBTest {

    @Test
    public void testToInt() {
        // Arrange: create a mock Converter that knows how to convert a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = mock(Converter.class);
        when(mockConverter.convert("123", Integer.class)).thenReturn(123);

        // Act: invoke the method under test
        Integer result = MapConversions.toInt("123", mockConverter);

        // Assert: the result should be the Integer value returned by the mock
        assertEquals(Integer.valueOf(123), result);

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert("123", Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
