package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class MapConversions_toFloat_6_STest {

    // Simple dummy class to force use of the Converter
    private static class Dummy {}

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        Dummy dummy = new Dummy();
        // Converter should be called only for the dummy instance
        when(mockConverter.convert(eq(dummy), eq(Float.class))).thenReturn(9.87f);
        // Also set a generic fallback for any other unexpected call (should not happen)
        when(mockConverter.convert(any(), eq(Float.class))).thenReturn(null);

        // Act & Assert

        // 1. Null input returns null without invoking the converter
        assertNull("Null source should produce null", MapConversions.toFloat(null, mockConverter));
        verify(mockConverter, never()).convert(isNull(), eq(Float.class));

        // 2. Numeric input (Integer) is converted via Number.floatValue()
        Float fromInt = MapConversions.toFloat(5, mockConverter);
        assertThat("Integer 5 should become Float 5.0", fromInt, is(5.0f));

        // 3. String input that parses as a float
        Float fromString = MapConversions.toFloat("3.14", mockConverter);
        assertThat("String \"3.14\" should become Float 3.14", fromString, is(closeTo(3.14f, 0.0001f)));

        // 4. Non‑numeric, non‑String input forces use of the Converter
        Float fromDummy = MapConversions.toFloat(dummy, mockConverter);
        assertThat("Dummy instance should be converted by the mock converter", fromDummy, is(9.87f));

        // Verify that the converter was called exactly once with the dummy instance
        verify(mockConverter, times(1)).convert(eq(dummy), eq(Float.class));
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockConverter);
    }
}
