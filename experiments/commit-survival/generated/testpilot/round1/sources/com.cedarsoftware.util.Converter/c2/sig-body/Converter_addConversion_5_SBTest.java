package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code Converter#addConversion(Class<?>, Class<?>, Convert<?>)} method.
 * The test verifies that the conversion function supplied is stored and used by the
 * {@code Converter} when a conversion is later requested.
 */
public class Converter_addConversion_5_SBTest {

    @Test
    public void testAddConversion() {
        // ------------------------------------------------------------
        // Arrange – create a mock Convert that turns a String into its length
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String, Integer> mockConvert = (Convert<String, Integer>) Mockito.mock(Convert.class);
        Mockito.when(mockConvert.convert("hello")).thenReturn(5);

        // ------------------------------------------------------------
        // Act – register the mock conversion with the Converter
        // ------------------------------------------------------------
        Convert<?, ?> returned = Converter.addConversion(String.class, Integer.class, mockConvert);

        // ------------------------------------------------------------
        // Assert – the method returns the same Convert instance we passed
        // ------------------------------------------------------------
        assertSame("addConversion should return the supplied Convert instance",
                mockConvert, returned);

        // ------------------------------------------------------------
        // Use the Converter to perform a conversion and verify the mock is invoked
        // ------------------------------------------------------------
        Integer result = Converter.convert("hello", Integer.class);
        assertEquals("The conversion result should be the value supplied by the mock",
                Integer.valueOf(5), result);

        // Verify that the mock's convert method was called exactly once with the expected argument
        Mockito.verify(mockConvert, Mockito.times(1)).convert("hello");
    }
}
