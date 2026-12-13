package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toString_4_SUTest {

    @Test
    public void testToString() {
        // ----- ByteBuffer input -------------------------------------------------
        ByteBuffer buffer = ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8));

        // Create a mock Converter that returns a non‑null ConverterOptions with a charset
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        String fromBuffer = ByteBufferConversions.toString(buffer, mockConverter);
        assertEquals("hello", fromBuffer);

        // ----- byte[] input ------------------------------------------------------
        byte[] bytes = "world".getBytes(StandardCharsets.UTF_8);
        String fromBytes = ByteBufferConversions.toString(bytes, null);
        assertEquals("world", fromBytes);

        // ----- CharSequence (String) input ---------------------------------------
        String original = "testString";
        String fromString = ByteBufferConversions.toString(original, null);
        // The method should return the same instance for a CharSequence
        assertSame(original, fromString);

        // ----- null input ---------------------------------------------------------
        assertNull(ByteBufferConversions.toString(null, null));

        // ----- unsupported type (e.g., Integer) ----------------------------------
        Integer unsupported = 42;
        assertNull(ByteBufferConversions.toString(unsupported, null));
    }
}
