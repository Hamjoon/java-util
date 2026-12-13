package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;

public class CharBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // A plain Converter instance – we do not need any special conversion logic
        // because we will pass a CharBuffer directly to the method under test.
        Converter converter = new Converter(new ConverterOptions());

        // ----- non‑empty input -------------------------------------------------
        String source = "Hello, World!";
        CharBuffer nonEmptyBuffer = CharBuffer.wrap(source);
        char[] result = CharBufferConversions.toCharArray(nonEmptyBuffer, converter);
        assertArrayEquals(source.toCharArray(), result);

        // ----- empty input -----------------------------------------------------
        CharBuffer emptyBuffer = CharBuffer.allocate(0);
        char[] emptyResult = CharBufferConversions.toCharArray(emptyBuffer, converter);
        // The method should return an empty array (length 0)
        assertEquals(0, emptyResult.length);
        // No need to check for a specific internal constant – just verify emptiness.
    }
}
