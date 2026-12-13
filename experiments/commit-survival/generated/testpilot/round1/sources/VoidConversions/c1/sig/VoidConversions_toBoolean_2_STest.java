package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toBoolean(Object, Converter)}.
 */
public class VoidConversions_toBoolean_2_STest {

    @Test
    public void testToBoolean() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the conversion for a non‑null value
        Mockito.when(mockConverter.convert(Boolean.class, "true")).thenReturn(Boolean.TRUE);

        // Act – convert a non‑null value
        Boolean nonNullResult = VoidConversions.toBoolean("true", mockConverter);

        // Assert – the result should be the stubbed Boolean.TRUE
        assertEquals(Boolean.TRUE, nonNullResult);
        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert(Boolean.class, "true");

        // Reset the mock to clear previous interactions
        Mockito.reset(mockConverter);

        // Act – convert a null value
        Boolean nullResult = VoidConversions.toBoolean(null, mockConverter);

        // Assert – the result should be null and the converter must not be called
        assertNull(nullResult);
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
