package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// enables non‑static @MethodSource if needed
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StringConversions_toStringBuffer_Test {

    /**
     * A mock of {@link ConverterOptions} – the real {@link Converter} does not need any
     *  specific configuration for the tests of {@code toStringBuffer}.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * The {@link Converter} instance passed to the method under test.
     */
    private Converter converter;

    /**
     * Simple POJO used to verify that {@code toString()} is honoured.
     */
    private static final class CustomObject {

        private final int id;

        private final String name;

        CustomObject(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomObject{id=" + id + ",name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter constructor expects a non‑null ConverterOptions instance.
        // Mockito provides a mock, which is sufficient because the method under test never
        // interacts with the Converter.
        converter = new Converter(mockOptions);
    }

    @Test
    void toStringBuffer_returnsNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertNull(result, "Expected null when the source object is null");
    }

    @Test
    void toStringBuffer_wrapsStringRepresentation() {
        // GIVEN
        Object source = "Hello, World!";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a non‑null source");
        assertEquals("Hello, World!", result.toString(), "StringBuffer should contain the source object's toString() value");
    }

    @Test
    void toStringBuffer_usesObjectToString_forNonStringObjects() {
        // GIVEN
        Object source = new CustomObject(42, "answer");
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuffer should contain the custom object's toString() value");
    }

    @Test
    void toStringBuffer_nullSource_nullConverter_returnsNull() {
        // GIVEN
        Object source = null;
        // explicit null as per test case
        Converter nullConverter = null;
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, nullConverter);
        // THEN
        assertNull(result, "Method must return null when source is null, even if converter is null");
    }

    @Test
    void toStringBuffer_nullSource_mockConverter_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertNull(result, "Method must return null when source is null, regardless of converter");
    }

    @Test
    void toStringBuffer_simpleString_returnsMatchingStringBuffer() {
        // GIVEN
        Object source = "simple string";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertEquals("simple string", result.toString(), "StringBuffer should contain the exact characters of the input string");
    }

    @Test
    void toStringBuffer_objectWithCustomToString_returnsCustomRepresentation() {
        // GIVEN
        Object source = new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        };
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertEquals("custom", result.toString(), "StringBuffer should reflect the overridden toString() value");
    }

    @Test
    void toStringBuffer_integerObject_isConvertedViaToString() {
        // GIVEN
        Object source = Integer.valueOf(12345);
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertEquals("12345", result.toString(), "Integer's toString() should be used to build the StringBuffer");
    }

    @Test
    void toStringBuffer_unicodeString_withMockConverter_preservesCharacters() {
        // GIVEN
        Object source = "unicode © test";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertEquals("unicode © test", result.toString(), "Unicode characters must be preserved unchanged");
    }

    @Test
    void toStringBuffer_emptyString_returnsEmptyStringBuffer() {
        // GIVEN
        Object source = "";
        // WHEN
        StringBuffer result = StringConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Result should never be null for a non‑null source");
        assertEquals("", result.toString(), "StringBuffer should be empty when source is an empty string");
    }

    @Test
    void toStringBuffer_toStringThrowsIllegalStateException_propagates() {
        // GIVEN
        Object source = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toStringBuffer(source, converter), "Method must propagate IllegalStateException thrown by from.toString()");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toStringBuffer_toStringThrowsIllegalArgumentException_withMockConverter_propagates() {
        // GIVEN
        Object source = new Object() {

            @Override
            public String toString() {
                throw new IllegalArgumentException("bad");
            }
        };
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toStringBuffer(source, converter), "Method must propagate IllegalArgumentException thrown by from.toString()");
        assertEquals("bad", ex.getMessage());
    }

    @Test
    void toStringBuffer_toStringThrowsIllegalStateException_nullConverter_propagates() {
        // GIVEN
        Object source = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };
        Converter nullConverter = null;
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toStringBuffer(source, nullConverter), "Even with a null converter, exceptions from from.toString() must be re‑thrown");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toStringBuffer_toStringReturnsNull_throwsNullPointerException() {
        // GIVEN
        Object source = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuffer(source, converter), "StringBuffer constructor receives null -> NullPointerException expected");
    }

    @Test
    void toStringBuffer_toStringReturnsNull_nullConverter_throwsNullPointerException() {
        // GIVEN
        Object source = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuffer(source, nullConverter), "NullPointerException must be thrown even when converter is null");
    }
}
