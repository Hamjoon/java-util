package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;
import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a mock Converter (the method under test does not use it for the
        // simple types we are exercising, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null
        assertNull(CharBufferConversions.toStringBuilder(null, mockConverter));

        // 2. String input – should be converted to a StringBuilder with same content
        String str = "Hello World";
        StringBuilder sbFromString = CharBufferConversions.toStringBuilder(str, mockConverter);
        assertNotNull(sbFromString);
        assertEquals(str, sbFromString.toString());

        // 3. StringBuilder input – should return the same instance (no copy)
        StringBuilder originalSb = new StringBuilder("Builder");
        StringBuilder sbFromSb = CharBufferConversions.toStringBuilder(originalSb, mockConverter);
        assertSame("Expected the same StringBuilder instance to be returned", originalSb, sbFromSb);

        // 4. CharSequence (StringBuilder also implements CharSequence, but test with a different impl)
        CharSequence cs = new StringBuilder("CharSeq");
        StringBuilder sbFromCs = CharBufferConversions.toStringBuilder(cs, mockConverter);
        assertNotNull(sbFromCs);
        assertEquals(cs.toString(), sbFromCs.toString());

        // 5. char[] input – should be appended correctly
        char[] chars = new char[] {'a', 'b', 'c', 'd'};
        StringBuilder sbFromArray = CharBufferConversions.toStringBuilder(chars, mockConverter);
        assertNotNull(sbFromArray);
        assertEquals(new String(chars), sbFromArray.toString());

        // 6. java.nio.CharBuffer – should be converted to a StringBuilder with same characters
        CharBuffer charBuffer = CharBuffer.wrap("NioBuffer");
        StringBuilder sbFromCharBuffer = CharBufferConversions.toStringBuilder(charBuffer, mockConverter);
        assertNotNull(sbFromCharBuffer);
        assertEquals(charBuffer.toString(), sbFromCharBuffer.toString());

        // 7. StringBuffer – should be converted correctly
        StringBuffer stringBuffer = new StringBuffer("StringBuf");
        StringBuilder sbFromStringBuffer = CharBufferConversions.toStringBuilder(stringBuffer, mockConverter);
        assertNotNull(sbFromStringBuffer);
        assertEquals(stringBuffer.toString(), sbFromStringBuffer.toString());

        // Verify that the mock converter was never interacted with (the conversion logic
        // for these types does not delegate to the Converter)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
