package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharArray(Object, Converter)}.
 */
public class CharBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // 1️⃣  When the source is a CharSequence (String), the method should return the
        //     character array directly and must NOT invoke the supplied Converter.
        Converter converterForString = Mockito.mock(Converter.class);
        char[] fromString = CharBufferConversions.toCharArray("hello", converterForString);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);
        // No interaction with the converter is expected for CharSequence inputs.
        Mockito.verifyZeroInteractions(converterForString);

        // 2️⃣  When the source is an arbitrary object that is NOT a CharSequence or char[],
        //     the method should delegate to the supplied Converter.
        Converter converterForObject = Mockito.mock(Converter.class);
        Object customObject = new Object(); // any non‑char‑array, non‑CharSequence object
        char[] expected = new char[]{'x', 'y', 'z'};
        // Stub the converter to return a known char[] for this object.
        Mockito.when(converterForObject.convert(customObject, char[].class)).thenReturn(expected);

        char[] fromObject = CharBufferConversions.toCharArray(customObject, converterForObject);
        assertArrayEquals(expected, fromObject);
        // Verify that the converter was indeed called with the correct arguments.
        Mockito.verify(converterForObject).convert(customObject, char[].class);
    }
}
