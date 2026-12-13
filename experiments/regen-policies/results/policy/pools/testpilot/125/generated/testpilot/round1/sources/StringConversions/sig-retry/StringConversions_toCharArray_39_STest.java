package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharArray(Object, Converter)}.
 */
public class StringConversions_toCharArray_39_STest {

    /**
     * Verify that a {@code null} source value causes a {@link NullPointerException}
     * (the current implementation of {@code StringConversions.toCharArray} does not
     * guard against a {@code null} source when the {@code Converter} argument is also
     * {@code null}).
     */
    @Test(expected = NullPointerException.class)
    public void testToCharArray_NullInput_ThrowsNPE() {
        // This call is expected to throw NPE according to the observed behaviour.
        StringConversions.toCharArray(null, null);
    }

    @Test
    public void testToCharArray_VariousInputs() {
        // 1. char[] input should be returned unchanged (same reference)
        char[] original = new char[]{'a', 'b'};
        char[] resultFromCharArray = StringConversions.toCharArray(original, null);
        assertSame("The same char[] instance should be returned", original, resultFromCharArray);

        // 2. String input should be converted to its char[] representation
        char[] resultFromString = StringConversions.toCharArray("xyz", null);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, resultFromString);

        // 3. Character input should become a single‑element char[]
        char[] resultFromCharacter = StringConversions.toCharArray(Character.valueOf('q'), null);
        assertArrayEquals(new char[]{'q'}, resultFromCharacter);

        // 4. byte[] input (UTF‑8) should be decoded to char[]
        byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
        char[] resultFromBytes = StringConversions.toCharArray(bytes, null);
        assertArrayEquals("hello".toCharArray(), resultFromBytes);

        // 5. An arbitrary object should be converted via the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class))).thenReturn("42");

        char[] resultFromObject = StringConversions.toCharArray(Integer.valueOf(42), mockConverter);
        assertArrayEquals(new char[]{'4', '2'}, resultFromObject);

        // Verify that the mock converter was actually invoked
        Mockito.verify(mockConverter).convert(Integer.valueOf(42), String.class);
    }
}
