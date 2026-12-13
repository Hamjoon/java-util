package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_STest {

    @Test
    public void testAddConversion() {
        // Arrange: create a fresh Converter with default options and a mock Convert implementation
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = Mockito.mock(Convert.class);
        // Stub the mock to return a predictable value for a known input
        Mockito.when(mockConvert.convert(Mockito.any()))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return "123".equals(arg) ? 123 : 0;
               });

        // Act: register the conversion
        Convert<?> returned = converter.addConversion(String.class, Integer.class, mockConvert);

        // Assert: the method should return the same Convert instance that was supplied
        assertSame("addConversion should return the supplied Convert instance", mockConvert, returned);

        // Act: use the newly registered conversion
        Integer result = converter.convert("123", Integer.class);

        // Assert: the conversion result should be the value supplied by the mock
        assertEquals(Integer.valueOf(123), result);

        // Verify: the mock's convert method was invoked exactly once with the expected argument
        Mockito.verify(mockConvert, Mockito.times(1)).convert("123");
    }
}
