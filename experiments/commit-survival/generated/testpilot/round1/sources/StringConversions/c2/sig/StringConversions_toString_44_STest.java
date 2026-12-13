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
        // ---------- 1. Non‑String value should be converted via the Converter ----------
        Converter mockConverterForNumber = Mockito.mock(Converter.class);
        // Stub: when converting an Integer to String, return a specific value.
        Mockito.when(mockConverterForNumber.convert(123, String.class)).thenReturn("converted");

        String resultFromNumber = StringConversions.toString(123, mockConverterForNumber);
        assertEquals("converted", resultFromNumber);
        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverterForNumber).convert(123, String.class);
        Mockito.verifyNoMoreInteractions(mockConverterForNumber);

        // ---------- 2. Passing a String should return the same instance without using the Converter ----------
        Converter mockConverterForString = Mockito.mock(Converter.class);
        String original = "alreadyString";

        String resultFromString = StringConversions.toString(original, mockConverterForString);
        // The method should return the original reference (no new String created).
        assertSame("String value should be returned unchanged", original, resultFromString);
        // No interaction with the converter is expected.
        Mockito.verifyZeroInteractions(mockConverterForString);

        // ---------- 3. Null input should yield null (and not invoke the Converter) ----------
        Converter mockConverterForNull = Mockito.mock(Converter.class);
        String resultFromNull = StringConversions.toString(null, mockConverterForNull);
        assertNull("Null input should produce null output", resultFromNull);
        Mockito.verifyZeroInteractions(mockConverterForNull);
    }
}
