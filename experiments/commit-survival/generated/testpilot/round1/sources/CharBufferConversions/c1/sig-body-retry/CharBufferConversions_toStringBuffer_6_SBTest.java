package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – a mock Converter that knows how to turn a CharBuffer into a CharBuffer
        Converter converter = Mockito.mock(Converter.class);
        CharBuffer helloBuffer = CharBuffer.wrap("hello");
        CharBuffer worldBuffer = CharBuffer.wrap("world");

        // Stub the converter for the two test values (identity conversion)
        Mockito.when(converter.convert(Mockito.eq(helloBuffer), Mockito.eq(CharBuffer.class)))
               .thenReturn(helloBuffer);
        Mockito.when(converter.convert(Mockito.eq(worldBuffer), Mockito.eq(CharBuffer.class)))
               .thenReturn(worldBuffer);
        // Stub the converter for a null source – the conversion should return null
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(CharBuffer.class)))
               .thenReturn(null);

        // Act – convert a non‑null value
        StringBuffer sbHello = CharBufferConversions.toStringBuffer(helloBuffer, converter);
        // Assert – the result is a non‑null StringBuffer containing the expected characters
        assertNotNull("StringBuffer should not be null for non‑null input", sbHello);
        assertEquals("hello", sbHello.toString());

        // Act – convert another non‑null value
        StringBuffer sbWorld = CharBufferConversions.toStringBuffer(worldBuffer, converter);
        // Assert – the result matches the second stubbed value
        assertNotNull("StringBuffer should not be null for non‑null input", sbWorld);
        assertEquals("world", sbWorld.toString());

        // Act – convert a null value
        StringBuffer sbNull = CharBufferConversions.toStringBuffer(null, converter);
        // Assert – the method should propagate the null result from toCharBuffer
        assertNull("StringBuffer should be null when source is null", sbNull);
    }
}
