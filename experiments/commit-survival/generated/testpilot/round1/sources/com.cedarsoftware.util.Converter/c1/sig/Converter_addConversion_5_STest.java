package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converter_addConversion_5_STest {

    @Test
    public void testAddConversion() {
        // Arrange: create a Converter instance and a mock Convert implementation
        Converter converter = new Converter();

        @SuppressWarnings("unchecked")
        Convert<Object> mockConversion = (Convert<Object>) mock(Convert.class);

        // Define the behaviour of the mock: when called with a String source and Integer target,
        // return the length of the string as an Integer.
        when(mockConversion.convert(any(), eq(Integer.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return (src instanceof String) ? ((String) src).length() : null;
        });

        // Act: register the conversion and then perform a conversion
        converter.addConversion(String.class, Integer.class, mockConversion);
        Integer result = converter.convert("hello", Integer.class);

        // Assert: the result should be the length of the string (5)
        assertEquals(Integer.valueOf(5), result);

        // Verify that the mock's convert method was invoked exactly once with the expected arguments
        verify(mockConversion, times(1)).convert(eq("hello"), eq(Integer.class));
        verifyNoMoreInteractions(mockConversion);
    }
}
