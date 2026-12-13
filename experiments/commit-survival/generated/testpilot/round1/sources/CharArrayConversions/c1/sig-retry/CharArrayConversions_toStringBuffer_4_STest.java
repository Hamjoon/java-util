package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuffer_4_STest {

    @Test
    public void testToStringBuffer() {
        // 1. Null source should throw NullPointerException (the method does not accept null)
        assertThrows(NullPointerException.class,
                () -> CharArrayConversions.toStringBuffer(null, null));

        // 2. char[] source should be converted to a StringBuffer with the same characters
        char[] chars = {'a', 'b', 'c'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(chars, null);
        assertNotNull(sb);
        assertEquals("abc", sb.toString());

        // 3. CharSequence (String) source should be converted correctly
        String str = "hello";
        sb = CharArrayConversions.toStringBuffer(str, null);
        assertNotNull(sb);
        assertEquals("hello", sb.toString());

        // 4. StringBuffer source should be returned unchanged (same instance)
        StringBuffer original = new StringBuffer("same");
        sb = CharArrayConversions.toStringBuffer(original, null);
        assertSame("StringBuffer instance should be returned unchanged", original, sb);

        // 5. Fallback conversion using a Converter mock
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer expected = new StringBuffer("converted");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(StringBuffer.class)))
               .thenReturn(expected);

        Object unknown = new Object();
        sb = CharArrayConversions.toStringBuffer(unknown, mockConverter);
        assertSame("Result should be the object returned by the mock converter", expected, sb);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, StringBuffer.class);
    }
}
