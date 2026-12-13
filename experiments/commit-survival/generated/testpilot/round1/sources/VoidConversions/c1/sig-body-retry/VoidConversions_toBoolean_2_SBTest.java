package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class VoidConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange: create a mock Converter (raw type, no generics)
        Converter mockConverter = mock(Converter.class);

        // Define behavior for a non‑null input
        when(mockConverter.convert(Boolean.class, "true")).thenReturn(Boolean.TRUE);
        when(mockConverter.convert(Boolean.class, "false")).thenReturn(Boolean.FALSE);

        // Act & Assert: non‑null input should be delegated to the converter
        Boolean resultTrue = VoidConversions.toBoolean("true", mockConverter);
        assertEquals(Boolean.TRUE, resultTrue);
        verify(mockConverter, times(1)).convert(Boolean.class, "true");

        Boolean resultFalse = VoidConversions.toBoolean("false", mockConverter);
        assertEquals(Boolean.FALSE, resultFalse);
        verify(mockConverter, times(1)).convert(Boolean.class, "false");

        // Act & Assert: null input should return Boolean.FALSE without invoking the converter
        Boolean resultNull = VoidConversions.toBoolean(null, mockConverter);
        assertEquals(Boolean.FALSE, resultNull);
        // Ensure the converter was never called with a null value
        verify(mockConverter, never()).convert(any(Class.class), isNull());
    }
}
