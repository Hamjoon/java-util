package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharBuffer(Object, Converter)}.
 */
public class StringConversions_toCharBuffer_41_SBTest {

    @Test
    public void testToCharBuffer() {
        // 1. Simple String input
        CharBuffer cbString = StringConversions.toCharBuffer("hello", null);
        assertEquals("hello", cbString.toString());

        // 2. Numeric input – should be converted via String.valueOf()
        CharBuffer cbNumber = StringConversions.toCharBuffer(12345, null);
        assertEquals("12345", cbNumber.toString());

        // 3. Custom object with overridden toString()
        Object custom = new Object() {
            @Override public String toString() {
                return "customObject";
            }
        };
        CharBuffer cbCustom = StringConversions.toCharBuffer(custom, null);
        assertEquals("customObject", cbCustom.toString());

        // 4. Verify that a provided Converter is ignored (no interaction)
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer cbWithConverter = StringConversions.toCharBuffer("withConverter", mockConverter);
        assertEquals("withConverter", cbWithConverter.toString());
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);
    }
}
