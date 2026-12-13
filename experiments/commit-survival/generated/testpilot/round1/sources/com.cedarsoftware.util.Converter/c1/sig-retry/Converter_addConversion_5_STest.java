package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converter_addConversion_5_STest {

    @Test
    public void testAddConversion() {
        // Arrange: obtain a Converter instance (singleton) and a mock Convert implementation
        Converter converter = Converter.getInstance();   // Converter has a private ctor; use the public accessor

        @SuppressWarnings("unchecked")
        Convert<Object> mockConversion = (Convert<Object>) mock(Convert.class);

        // Define the behaviour of the mock: when called with a String source and Integer target,
        // return the length of the string as an Integer.
        when(mockConversion.convert(any(), any()))
                .thenAnswer(invocation -> {
                    Object src = invocation.getArgument(0);
                    // The second argument is a Class<?> – we ignore it because we only care about the source type
                    return (src instanceof String) ? ((String) src).length() : null;
                });

        // Act: register the conversion and then perform a conversion
        converter.addConversion(String.class, Integer.class, mockConversion);
        Integer result = converter.convert("hello", Integer.class);

        // Assert: the result should be the length of the string (5)
        assertEquals(Integer.valueOf(5), result);

        // Verify that the mock's convert method was invoked exactly once with the expected arguments
        verify(mockConversion, times(1)).convert(eq("hello"), (Class<Integer>) eq(Integer.class));
        verifyNoMoreInteractions(mockConversion);
    }
}
