package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;
import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter that simply returns the supplied String representation
        Converter converter = Mockito.mock(Converter.class);

        // Generic conversion: if the source is a byte[] use UTF‑8, otherwise call toString()
        Mockito.when(converter.convert(ArgumentMatchers.any(), ArgumentMatchers.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   if (from instanceof byte[]) {
                       return new String((byte[]) from, StandardCharsets.UTF_8);
                   }
                   return from == null ? "null" : from.toString();
               });

        // More specific stub for non‑byte[] arguments – return a known string "mocked"
        Mockito.when(converter.convert(
                ArgumentMatchers.argThat(arg -> !(arg instanceof byte[])),
                ArgumentMatchers.eq(String.class)))
               .thenReturn("mocked");

        // Act & Assert – conversion of a generic Object (its toString() is replaced by "mocked")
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
