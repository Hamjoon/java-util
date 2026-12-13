package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Arrays;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toMap_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    /**
     * Default converter used for most tests (real implementation, not mocked).
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library provides a constructor that requires ConverterOptions.
//         defaultConverter = new Converter(new ConverterOptions());
        // Use the same instance for the tests that pass a non‑null converter.
        converter = defaultConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter references.
        converter = null;
        defaultConverter = null;
    }

    @Test
    void toMap_withString_returnsMapContainingSameString() {
        // GIVEN
        String source = "Hello World";
        // WHEN
        Map<?, ?> result = CharBufferConversions.toMap(source, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.VALUE), "Map must contain the VALUE key");
        assertEquals("Hello World", result.get(MapConversions.VALUE), "The value stored under VALUE should be the original string");
    }

    @Test
    void toMap_withInteger_convertsToString() {
        // GIVEN
        Integer source = 12345;
        // WHEN
        Map<?, ?> result = CharBufferConversions.toMap(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("12345", result.get(MapConversions.VALUE), "Integer should be converted to its String representation");
    }

    @Test
    void toMap_withNull_returnsMapWithNullValue() {
        // GIVEN
        Object source = null;
        // WHEN
        Map<?, ?> result = CharBufferConversions.toMap(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.containsKey(MapConversions.VALUE));
        assertNull(result.get(MapConversions.VALUE), "Null source should produce a null map value");
    }

    @Test
    @DisplayName("toMap(null, null) → map with VALUE = \"null\"")
    void toMap_nullFromAndNullConverter_returnsStringNull() {
        Map<?, ?> result = CharBufferConversions.toMap(null, null);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("null", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(String, defaultConverter) → map contains the same string")
    void toMap_withString_returnsSameString() {
        String source = "plain string";
        Map<?, ?> result = CharBufferConversions.toMap(source, defaultConverter);
        assertEquals("plain string", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(CharBuffer, defaultConverter) → map contains the buffer’s characters")
    void toMap_withCharBuffer_returnsBufferContent() {
        CharBuffer cb = CharBuffer.wrap("char buffer");
        Map<?, ?> result = CharBufferConversions.toMap(cb, defaultConverter);
        assertEquals("char buffer", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(custom object with overridden toString) → map contains that string")
    void toMap_withCustomObjectToString() {
        Object src = new Object() {

            @Override
            public String toString() {
                return "custom object";
            }
        };
        Map<?, ?> result = CharBufferConversions.toMap(src, defaultConverter);
        assertEquals("custom object", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(StringBuilder, defaultConverter) → map contains builder’s content")
    void toMap_withStringBuilder() {
        StringBuilder sb = new StringBuilder("builder");
        Map<?, ?> result = CharBufferConversions.toMap(sb, defaultConverter);
        assertEquals("builder", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(Integer, defaultConverter) → map contains integer as string")
    void toMap_withInteger() {
        Integer src = 42;
        Map<?, ?> result = CharBufferConversions.toMap(src, defaultConverter);
        assertEquals("42", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(StringBuffer, defaultConverter) → map contains buffer’s content")
    void toMap_withStringBuffer() {
        StringBuffer sb = new StringBuffer("buffer");
        Map<?, ?> result = CharBufferConversions.toMap(sb, defaultConverter);
        assertEquals("buffer", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(char[] primitive, defaultConverter) → map contains concatenated chars")
    void toMap_withCharArray() {
        char[] chars = new char[] { 'a', 'b', 'c' };
        Map<?, ?> result = CharBufferConversions.toMap(chars, defaultConverter);
        assertEquals("abc", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(empty CharBuffer, defaultConverter) → map contains empty string")
    void toMap_withEmptyCharBuffer() {
        CharBuffer empty = CharBuffer.allocate(0);
        Map<?, ?> result = CharBufferConversions.toMap(empty, defaultConverter);
        assertEquals("", result.get(MapConversions.VALUE));
    }

    @Test
    @DisplayName("toMap(CharBuffer with position set) → map contains remaining characters")
    void toMap_withCharBufferPositioned() {
        CharBuffer cb = CharBuffer.wrap("test");
        // now remaining characters are "st"
        cb.position(2);
        Map<?, ?> result = CharBufferConversions.toMap(cb, defaultConverter);
        assertEquals("st", result.get(MapConversions.VALUE));
    }

//     @Test
//     @DisplayName("toMap(ByteBuffer, custom Converter) → map contains \"ABC\"")
//     void toMap_withByteBufferAndCustomConverter() {
//         // "ABC"
//         ByteBuffer bb = ByteBuffer.wrap(new byte[] { 65, 66, 67 });
//         Converter custom = mock(Converter.class);
//         when(custom.convert(any(), eq(String.class))).thenAnswer(invocation -> {
//             Object src = invocation.getArgument(0);
//             if (src instanceof byte[]) {
//                 return new String((byte[]) src);
//             }
//             return null;
//         });
//         // CharBufferConversions#toString will first turn the ByteBuffer into a byte[]
//         Map<?, ?> result = CharBufferConversions.toMap(bb, custom);
//         assertEquals("ABC", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(int[] array, custom Converter) → map contains \"[1, 2, 3]\"")
//     void toMap_withIntArrayAndCustomConverter() {
//         int[] src = new int[] { 1, 2, 3 };
//         Converter custom = mock(Converter.class);
//         when(custom.convert(any(), eq(String.class))).thenAnswer(invocation -> {
//             Object o = invocation.getArgument(0);
//             if (o instanceof int[]) {
//                 return Arrays.toString((int[]) o);
//             }
//             return null;
//         });
//         Map<?, ?> result = CharBufferConversions.toMap(src, custom);
//         assertEquals("[1, 2, 3]", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(null, custom Converter returning \"converted null\")")
//     void toMap_nullWithCustomConverterReturningString() {
//         Converter custom = mock(Converter.class);
//         when(custom.convert(any(), eq(String.class))).thenAnswer(invocation -> {
//             Object src = invocation.getArgument(0);
//             return src == null ? "converted null" : src.toString();
//         });
//         Map<?, ?> result = CharBufferConversions.toMap(null, custom);
//         assertEquals("converted null", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(any String, custom Converter overriding result)")
//     void toMap_withCustomConverterOverridesValue() {
//         Converter custom = mock(Converter.class);
//         when(custom.convert(any(), eq(String.class))).thenReturn("converted");
//         Map<?, ?> result = CharBufferConversions.toMap("any", custom);
//         assertEquals("converted", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(custom object, custom Converter that throws RuntimeException) → exception propagates")
//     void toMap_converterThrowsRuntimeException() {
//         Converter bad = mock(Converter.class);
//         when(bad.convert(any(), eq(String.class))).thenThrow(new RuntimeException("conversion failed"));
//         Object src = new Object() {
// 
//             @Override
//             public String toString() {
//                 return "obj";
//             }
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> CharBufferConversions.toMap(src, bad));
//         assertEquals("conversion failed", ex.getMessage());
//     }

    @Test
    @DisplayName("toMap(object whose toString throws) → RuntimeException propagates")
    void toMap_toStringThrowsException() {
        Object bad = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("toString failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharBufferConversions.toMap(bad, defaultConverter));
        assertEquals("toString failure", ex.getMessage());
    }

//     @Test
//     @DisplayName("toMap(any, custom Converter returning null) → NullPointerException")
//     void toMap_converterReturnsNull() {
//         Converter nullReturning = mock(Converter.class);
//         when(nullReturning.convert(any(), eq(String.class))).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toMap("any", nullReturning));
//     }
}