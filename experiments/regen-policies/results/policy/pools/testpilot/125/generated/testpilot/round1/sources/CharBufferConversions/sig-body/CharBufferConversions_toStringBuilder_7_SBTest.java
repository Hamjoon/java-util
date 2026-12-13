package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // -----------------------------------------------------------------
        // 1. Verify that a custom object is converted via the supplied Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer customBuffer = CharBuffer.wrap("customValue");
        // Expect the converter to be asked to convert the Integer 42 to a CharBuffer
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(CharBuffer.class)))
               .thenReturn(customBuffer);

        StringBuilder sbFromCustom = CharBufferConversions.toStringBuilder(42, mockConverter);
        assertEquals("customValue", sbFromCustom.toString());

        // Ensure the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(42, CharBuffer.class);

        // -----------------------------------------------------------------
        // 2. Verify that a CharSequence (String) is handled directly without invoking the Converter
        // -----------------------------------------------------------------
        Converter noCallConverter = Mockito.mock(Converter.class);
        StringBuilder sbFromString = CharBufferConversions.toStringBuilder("hello world", noCallConverter);
        assertEquals("hello world", sbFromString.toString());

        // The converter should not have been used at all for a plain String
        Mockito.verifyNoInteractions(noCallConverter);
    }
}
