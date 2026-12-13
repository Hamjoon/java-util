package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBufferConversions#toString(Object, Converter)}.
 */
public class StringBufferConversions_toString_1_STest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1) When the source object is a CharSequence (e.g., StringBuilder),
        //    the method should return the CharSequence's string representation
        //    without delegating to the supplied Converter.
        // -----------------------------------------------------------------
        Converter charSeqConverter = Mockito.mock(Converter.class);
        StringBuilder sb = new StringBuilder("charSeq");
        String fromCharSeq = StringBufferConversions.toString(sb, charSeqConverter);
        assertEquals("charSeq", fromCharSeq);
        // No conversion should have been attempted.
        Mockito.verifyNoInteractions(charSeqConverter);

        // -----------------------------------------------------------------
        // 2) When the source object is NOT a CharSequence, the method must
        //    delegate to the Converter, asking it to convert the object to a
        //    String. The result from the Converter should be returned.
        // -----------------------------------------------------------------
        Converter genericConverter = Mockito.mock(Converter.class);
        Integer number = 42;
        Mockito.when(genericConverter.convert(number, String.class)).thenReturn("forty‑two");

        String fromNonCharSeq = StringBufferConversions.toString(number, genericConverter);
        assertEquals("forty‑two", fromNonCharSeq);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(genericConverter, Mockito.times(1)).convert(number, String.class);
    }
}
