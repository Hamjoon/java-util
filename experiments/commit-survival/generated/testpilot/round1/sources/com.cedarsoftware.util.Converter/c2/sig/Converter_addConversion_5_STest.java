package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_5_STest {

    @Test
    public void testAddConversion() {
        // Arrange – a fresh Converter and two mock conversion functions
        Converter converter = new Converter();
        @SuppressWarnings("unchecked")
        Convert<String, Integer> firstConversion = (Convert<String, Integer>) Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<String, Integer> secondConversion = (Convert<String, Integer>) Mockito.mock(Convert.class);

        // Define behaviour for the first mock
        Mockito.when(firstConversion.convert("42")).thenReturn(42);
        // Define behaviour for the second mock
        Mockito.when(secondConversion.convert("42")).thenReturn(4242);

        // Act – add the first conversion
        Convert<?, ?> previous = converter.addConversion(String.class, Integer.class, firstConversion);

        // Assert – there was no previous conversion
        assertNull("The first addition should return null because no conversion existed yet", previous);

        // Verify that the converter now uses the first conversion
        Object result1 = converter.convert("42", Integer.class);
        assertEquals("Converter should delegate to the first mock conversion", 42, result1);
        Mockito.verify(firstConversion, Mockito.times(1)).convert("42");

        // Act – add a second conversion for the same source/target pair
        Convert<?, ?> previousSecond = converter.addConversion(String.class, Integer.class, secondConversion);

        // Assert – the previous conversion returned should be the first mock
        assertSame("The previous conversion should be the first mock", firstConversion, previousSecond);

        // Verify that the converter now uses the second conversion
        Object result2 = converter.convert("42", Integer.class);
        assertEquals("Converter should delegate to the second mock conversion after replacement", 4242, result2);
        Mockito.verify(secondConversion, Mockito.times(1)).convert("42");

        // Ensure the first conversion is no longer invoked
        Mockito.verifyNoMoreInteractions(firstConversion);
    }
}
