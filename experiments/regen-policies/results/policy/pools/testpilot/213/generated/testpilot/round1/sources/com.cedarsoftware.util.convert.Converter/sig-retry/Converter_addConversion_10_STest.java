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
        // Arrange – create a fresh Converter instance with default options
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Mock a conversion from String → Integer
        @SuppressWarnings("unchecked")
        Convert<String> firstMock = Mockito.mock(Convert.class);
        Mockito.when(firstMock.convert(Mockito.anyString(),
                Mockito.<Class<Integer>>eq(Integer.class)))
               .thenReturn(123);

        // Act – add the first conversion
        Convert<?> previous = converter.addConversion(String.class, Integer.class, firstMock);

        // Assert – the first addition should return null (no previous conversion)
        assertNull("First addition should return null", previous);

        // Verify that the converter now uses the mocked conversion
        Object firstResult = converter.convert("any string", Integer.class);
        assertEquals("Converter should return the value supplied by the first mock", 123, firstResult);

        // Arrange – mock a second conversion for the same source/target pair
        @SuppressWarnings("unchecked")
        Convert<String> secondMock = Mockito.mock(Convert.class);
        Mockito.when(secondMock.convert(Mockito.anyString(),
                Mockito.<Class<Integer>>eq(Integer.class)))
               .thenReturn(456);

        // Act – add the second conversion
        Convert<?> returnedPrev = converter.addConversion(String.class, Integer.class, secondMock);

        // Assert – the method should return the previously registered conversion (firstMock)
        assertSame("addConversion should return the previously registered Convert instance",
                firstMock, returnedPrev);

        // Verify that the new conversion now takes precedence
        Object secondResult = converter.convert("another string", Integer.class);
        assertEquals("Converter should now return the value supplied by the second mock", 456, secondResult);
    }
}
