package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter that simply returns the supplied String representation
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   // Mimic a very simple conversion: if the source is a byte[] use UTF‑8,
                   // otherwise call toString()
                   if (from instanceof byte[]) {
                       return new String((byte[]) from, StandardCharsets.UTF_8);
                   }
                   return from == null ? "null" : from.toString();
               });

        // Act & Assert – conversion of a generic Object (its toString() is "java.lang.Object@…")
        // We force the mock to return a known string for this case.
        Mockito.when(converter.convert(Mockito.anyObject(), Mockito.eq(String.class)))
               .thenReturn("mocked");
        char[] charsFromObject = ByteArrayConversions.toCharArray(new Object(), converter);
        assertArrayEquals(new char[]{'m','o','c','k','e','d'}, charsFromObject);

        // Act & Assert – conversion of a byte[] containing UTF‑8 characters
        byte[] bytes = "abc".getBytes(StandardCharsets.UTF_8);
        char[] charsFromBytes = ByteArrayConversions.toCharArray(bytes, converter);
        assertArrayEquals(new char[]{'a','b','c'}, charsFromBytes);

        // Act & Assert – conversion of a String (the mock will return the same string)
        String sourceString = "HelloWorld";
        char[] charsFromString = ByteArrayConversions.toCharArray(sourceString, converter);
        assertArrayEquals(sourceString.toCharArray(), charsFromString);
    }
}
