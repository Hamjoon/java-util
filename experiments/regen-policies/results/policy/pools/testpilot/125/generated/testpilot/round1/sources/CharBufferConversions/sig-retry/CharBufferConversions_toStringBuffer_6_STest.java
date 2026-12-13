package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toStringBuffer_6_STest {

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullInput_ThrowsNPE() {
        // Mock Converter – not used because the method should fail before delegating
        Converter mockConverter = mock(Converter.class);
        // Passing null should trigger a NullPointerException inside the implementation
        CharBufferConversions.toStringBuffer(null, mockConverter);
    }

    @Test
    public void testToStringBuffer_OtherCases() {
        // Mock Converter – only used for the fallback branch (unsupported types)
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(123), eq(StringBuffer.class)))
                .thenReturn(new StringBuffer("123"));

        // 1. Input already a StringBuffer – should return the same instance
        StringBuffer sbOriginal = new StringBuffer("already");
        StringBuffer sbResult = CharBufferConversions.toStringBuffer(sbOriginal, mockConverter);
        assertSame("Should return the original StringBuffer instance", sbOriginal, sbResult);

        // 2. Input a String – should be converted to a new StringBuffer with same content
        String str = "hello";
        StringBuffer sbFromString = CharBufferConversions.toStringBuffer(str, mockConverter);
        assertNotSame("Should not be the same instance as the original String", sbFromString, str);
        assertEquals("Content should match the original String", str, sbFromString.toString());

        // 3. Input a StringBuilder – should be converted to a new StringBuffer
        StringBuilder sbuilder = new StringBuilder("builder");
        StringBuffer sbFromBuilder = CharBufferConversions.toStringBuffer(sbuilder, mockConverter);
        assertEquals("Content should match the original StringBuilder", sbuilder.toString(), sbFromBuilder.toString());

        // 4. Input a char[] – should be converted to a new StringBuffer
        char[] chars = new char[] {'a', 'b', 'c'};
        StringBuffer sbFromChars = CharBufferConversions.toStringBuffer(chars, mockConverter);
        assertEquals("abc", sbFromChars.toString());

        // 5. Input a byte[] – should be converted to a new StringBuffer using platform default charset
        byte[] bytes = new byte[] {'x', 'y'};
        StringBuffer sbFromBytes = CharBufferConversions.toStringBuffer(bytes, mockConverter);
        assertEquals("xy", sbFromBytes.toString());

        // 6. Input an unsupported type – should delegate to the Converter
        Integer number = 123;
        StringBuffer sbFromNumber = CharBufferConversions.toStringBuffer(number, mockConverter);
        assertEquals("123", sbFromNumber.toString());

        // Verify that the mock converter was indeed called for the Integer case
        verify(mockConverter, times(1)).convert(eq(number), eq(StringBuffer.class));
    }
}
