package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_10_STest {

    @Test
    public void testAddConversion() {
        // Arrange: create a fresh Converter with default options and a mock Convert implementation
        Converter converter = new Converter(new ConverterOptions());

        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) Mockito.mock(Convert.class);
        // The mock will return a fixed Integer when invoked
        Mockito.when(mockConvert.convert(Mockito.<Object>any(),
                                         Mockito.<Class<Integer>>eq(Integer.class)))
               .thenReturn(42);

        // Act: add the conversion from String to Integer
        Convert<?> previous = converter.addConversion(String.class, Integer.class, mockConvert);

        // Assert: there was no previous conversion registered
        assertNull("Expected no previous conversion for String->Integer", previous);

        // Use the newly registered conversion
        Object result = converter.convert("any string", (Class<Integer>) Integer.class);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConvert, Mockito.times(1))
               .convert("any string", Integer.class);

        // The result should be the value supplied by the mock
        assertThat(result, is((Object) 42));
    }
}
