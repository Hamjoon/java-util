package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class VoidConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange – a mock Converter that will be used for non‑null values
        Converter mockConverter = mock(Converter.class);

        // Act & Assert – null input should yield Boolean.FALSE without invoking the converter
        Boolean nullResult = VoidConversions.toBoolean(null, mockConverter);
        assertEquals(Boolean.FALSE, nullResult);
        verifyNoInteractions(mockConverter);

        // Arrange – define the behaviour of the mock for a specific non‑null input
        when(mockConverter.convert(Boolean.class, "true")).thenReturn(Boolean.TRUE);

        // Act – convert a non‑null value
        Boolean trueResult = VoidConversions.toBoolean("true", mockConverter);

        // Assert – the result should be the value supplied by the mock converter
        assertEquals(Boolean.TRUE, trueResult);
        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(Boolean.class, "true");
    }
}
