package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_SDTest {

    @Test
    public void testAddConversion() {
        // Arrange – create a fresh Converter with default options and two mock Convert implementations
        ConverterOptions options = new ConverterOptions();               // default options
        Converter converter = new Converter(options);                     // the required ctor

        @SuppressWarnings("unchecked")
        Convert<Integer> firstConversion = (Convert<Integer>) Mockito.mock(Convert.class);
        // first conversion returns the length of the supplied String
        Mockito.when(firstConversion.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> {
                   Object src = invocation.getArgument(0);
                   return ((String) src).length();
               });

        @SuppressWarnings("unchecked")
        Convert<Integer> secondConversion = (Convert<Integer>) Mockito.mock(Convert.class);
        // second conversion always returns the constant 42
        Mockito.when(secondConversion.convert(Mockito.any(), Mockito.any()))
               .thenReturn(42);

        // Act – add the first conversion
        Convert<?> priorFirst = converter.addConversion(String.class, Integer.class, firstConversion);

        // Assert – there was no prior conversion
        assertNull("The first addition should return null because no prior conversion existed", priorFirst);

        // Verify that the conversion is actually used by the Converter
        Object result1 = converter.convert("abc", Integer.class);
        assertEquals("The first conversion should return the length of the string", 3, result1);

        // Act – add a second conversion for the same source/target pair
        Convert<?> priorSecond = converter.addConversion(String.class, Integer.class, secondConversion);

        // Assert – the prior conversion returned should be the first one we added
        assertSame("The second addition should return the previously registered conversion",
                   firstConversion, priorSecond);

        // Verify that the new conversion now takes effect
        Object result2 = converter.convert("any string", Integer.class);
        assertEquals("The second conversion should return the constant 42", 42, result2);
    }
}
