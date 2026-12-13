package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 *
 * The current implementation of {@code StringConversions.toString(Object, Converter)}
 * does not delegate to the supplied {@link Converter}; it simply returns the
 * {@code toString()} representation of the supplied object (or {@code null} if the
 * object itself is {@code null}).  This test verifies that behaviour.
 */
public class StringConversions_toString_44_STest {

    @Test
    public void testToStringUsesObjectToStringWhenConverterIsProvided() {
        // Arrange – create a mock Converter (it should not be used)
        Converter mockConverter = Mockito.mock(Converter.class);
        Object sampleObject = new Object();

        // Act – convert a non‑null object
        String result = StringConversions.toString(sampleObject, mockConverter);

        // Assert – the result is the object's own toString() value and the converter is never called
        assertEquals(sampleObject.toString(), result);
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToStringReturnsNullForNullInput() {
        // Arrange – a mock Converter (again, it should not be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a null reference
        String nullResult = StringConversions.toString(null, mockConverter);

        // Assert – null input yields null output and no interaction with the converter
        assertNull(nullResult);
        Mockito.verifyNoInteractions(mockConverter);
    }
}
