package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link CharArrayConversions#toCharBuffer(Object, Converter)}.
 *
 * The original test attempted to pass a {@link String} directly to the method,
 * which caused a {@code ClassCastException} because the implementation only
 * supports {@code char[]} (or a {@link CharBuffer}) as the source type.
 * The test now converts the {@code String} to a {@code char[]} before invoking
 * the conversion method, matching the contract of the production code.
 */
public class CharArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // --------------------------------------------------------------------
        // 1. Convert a char[] array – should produce a CharBuffer with identical content
        // --------------------------------------------------------------------
        char[] chars = new char[] { 'x', 'y', 'z' };
        CharBuffer fromArray = CharArrayConversions.toCharBuffer(chars, Mockito.mock(Converter.class));
        assertNotNull("Resulting CharBuffer must not be null", fromArray);
        assertEquals("CharBuffer length must match source array length", chars.length, fromArray.remaining());
        assertThat(fromArray.toString(), is("xyz"));

        // --------------------------------------------------------------------
        // 2. Convert a String – the method only accepts char[] or CharBuffer,
        //    so we convert the String to a char[] first.
        // --------------------------------------------------------------------
        String sourceString = "hello world";
        CharBuffer fromString = CharArrayConversions.toCharBuffer(sourceString.toCharArray(),
                                                                Mockito.mock(Converter.class));
        assertNotNull("Resulting CharBuffer must not be null for a String source", fromString);
        assertEquals("CharBuffer content must match the original String", sourceString, fromString.toString());

        // --------------------------------------------------------------------
        // 3. Pass an existing CharBuffer – should return the same instance (no copy)
        // --------------------------------------------------------------------
        CharBuffer originalBuffer = CharBuffer.wrap("already a buffer");
        CharBuffer fromBuffer = CharArrayConversions.toCharBuffer(originalBuffer, Mockito.mock(Converter.class));
        assertSame("When the source is already a CharBuffer the same instance must be returned",
                   originalBuffer, fromBuffer);

        // --------------------------------------------------------------------
        // 4. Unsupported type – should delegate to the supplied Converter
        // --------------------------------------------------------------------
        Integer unsupported = 12345;
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expected = CharBuffer.wrap("12345");
        // define mock behaviour
        Mockito.when(mockConverter.convert(unsupported, CharBuffer.class)).thenReturn(expected);

        CharBuffer fromUnsupported = CharArrayConversions.toCharBuffer(unsupported, mockConverter);
        // verify delegation
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unsupported, CharBuffer.class);
        // verify result
        assertSame("Result must be the CharBuffer returned by the mock converter", expected, fromUnsupported);
    }
}
