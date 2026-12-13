package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 */
public class StringConversions_toString_44_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that returns a known string for a specific input
        Converter mockConverter = Mockito.mock(Converter.class);
        Object sampleObject = new Object();
        Mockito.when(mockConverter.convert(sampleObject, String.class)).thenReturn("converted‑value");

        // Act – convert a non‑null object
        String result = StringConversions.toString(sampleObject, mockConverter);

        // Assert – the mock's return value is used and the converter is invoked correctly
        assertEquals("converted‑value", result);
        Mockito.verify(mockConverter).convert(sampleObject, String.class);

        // Act – convert a null reference (should return null and not invoke the converter)
        String nullResult = StringConversions.toString(null, mockConverter);

        // Assert – null input yields null output and no interaction with the converter
        assertNull(nullResult);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
