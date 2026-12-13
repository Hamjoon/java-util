package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // -----------------------------------------------------------------
        // 1) When the source object is a CharSequence (e.g., String) the
        //    method should create a new StringBuilder containing the same
        //    characters and must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        Converter converterForCharSeq = Mockito.mock(Converter.class);
        String sourceString = "hello world";

        StringBuilder sbFromString = CharBufferConversions.toStringBuilder(sourceString, converterForCharSeq);
        assertNotNull("Resulting StringBuilder must not be null", sbFromString);
        assertEquals("StringBuilder content must match the source CharSequence",
                     sourceString, sbFromString.toString());

        // Verify that the converter was never used for a CharSequence input.
        Mockito.verifyZeroInteractions(converterForCharSeq);

        // -----------------------------------------------------------------
        // 2) When the source object is NOT a CharSequence, CharBuffer,
        //    char[] or similar, the method must delegate to the supplied
        //    Converter. The test supplies a mock Converter that returns a
        //    pre‑constructed StringBuilder and verifies that the same instance
        //    is returned.
        // -----------------------------------------------------------------
        Converter converterForObject = Mockito.mock(Converter.class);
        Object customObject = new Object();
        StringBuilder expectedBuilder = new StringBuilder("converted by mock");

        // Configure the mock to return the expected StringBuilder.
        Mockito.when(converterForObject.convert(customObject, StringBuilder.class))
               .thenReturn(expectedBuilder);

        StringBuilder sbFromObject = CharBufferConversions.toStringBuilder(customObject, converterForObject);
        assertSame("The StringBuilder returned must be the one supplied by the Converter",
                   expectedBuilder, sbFromObject);

        // Verify that the converter was called exactly once with the correct arguments.
        Mockito.verify(converterForObject).convert(customObject, StringBuilder.class);
        Mockito.verifyNoMoreInteractions(converterForObject);
    }
}
