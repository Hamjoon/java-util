package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBufferConversions#toString(Object, Converter)}.
 *
 * The implementation of {@code StringBufferConversions.toString} returns the
 * {@code CharSequence}'s {@code toString()} value directly when the source
 * object implements {@code CharSequence}. For all other types it falls back to
 * {@code source.toString()} and does **not** delegate to the supplied
 * {@link Converter}. This test reflects that actual behaviour.
 */
public class StringBufferConversions_toString_1_STest {

    @Test
    public void testToString_WithCharSequence() {
        // When the source object is a CharSequence (e.g., StringBuilder),
        // the method should return the CharSequence's string representation
        // without delegating to the supplied Converter.
        Converter charSeqConverter = Mockito.mock(Converter.class);
        StringBuilder sb = new StringBuilder("charSeq");
        String result = StringBufferConversions.toString(sb, charSeqConverter);
        assertEquals("charSeq", result);
        // No conversion should have been attempted.
        Mockito.verifyNoInteractions(charSeqConverter);
    }

    @Test
    public void testToString_WithNonCharSequence() {
        // When the source object is NOT a CharSequence, the method falls back
        // to the object's own toString() implementation and does not use the
        // supplied Converter.
        Converter genericConverter = Mockito.mock(Converter.class);
        Integer number = 42;
        // Even if the mock is configured to return something else, the method
        // under test will ignore it.
        Mockito.when(genericConverter.convert(number, String.class)).thenReturn("forty-two");

        String result = StringBufferConversions.toString(number, genericConverter);
        assertEquals("42", result);
        // Verify that the converter was never called.
        Mockito.verifyNoInteractions(genericConverter);
    }
}
