package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toStringBuffer_Test {

    @Mock
    private Converter // Converter is not used by the method but we verify no interaction
    mockConverter;

    /**
     * Simple POJO with an overridden {@code toString()} returning a constant.
     */
    static class TestObject {

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

    /**
     * Object whose {@code toString()} deliberately throws a RuntimeException.
     */
    static class ExceptionThrowingToString {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Object whose {@code toString()} returns {@code null}.
     */
    static class NullToString {

        @Override
        public String toString() {
            return null;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never interacts with the mock Converter
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toStringBuffer_returnsNullWhenInputIsNull() {
        StringBuffer result = StringConversions.toStringBuffer(null, mockConverter);
        assertNull(result, "Expected null when the source object is null");
    }

    @Test
    void toStringBuffer_wrapsStringCorrectly() {
        String source = "hello world";
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result, "Result should not be null for non‑null input");
        assertEquals(source, result.toString(), "StringBuffer content should match the source string");
    }

    @Test
    void toStringBuffer_usesObjectToStringForNonString() {
        Object source = new Object() {

            @Override
            public String toString() {
                return "customObjectString";
            }
        };
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("customObjectString", result.toString(), "StringBuffer should contain the result of the object's toString()");
    }

    @Test
    void toStringBuffer_wrapsIntegerCorrectly() {
        Integer source = 12345;
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("12345", result.toString(), "StringBuffer should contain the integer's string representation");
    }

    @Test
    void toStringBuffer_customObjectToStringIsUsed() {
        TestObject source = new TestObject();
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("CustomObject", result.toString(), "StringBuffer should contain the overridden toString() value");
    }

    @Test
    void toStringBuffer_propagatesExceptionFromToString() {
        ExceptionThrowingToString source = new ExceptionThrowingToString();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> StringConversions.toStringBuffer(source, mockConverter), "Expected the RuntimeException from the object's toString()");
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void toStringBuffer_emptyStringProducesEmptyBuffer() {
        String source = "";
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("", result.toString(), "Empty string input should result in an empty StringBuffer");
    }

    @Test
    void toStringBuffer_preservesUnicodeAndEmoji() {
        String source = "特殊字符😀";
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals(source, result.toString(), "Unicode characters and emoji must be preserved");
    }

    @Test
    void toStringBuffer_booleanIsConvertedViaToString() {
        Boolean source = Boolean.TRUE;
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("true", result.toString(), "Boolean true should become the string \"true\"");
    }

    @Test
    void toStringBuffer_stringBuilderIsConvertedUsingToString() {
        StringBuilder source = new StringBuilder("Builder");
        StringBuffer result = StringConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("Builder", result.toString(), "StringBuilder's toString() result should be placed into the StringBuffer");
    }

    @Test
    void toStringBuffer_nullFromToStringLeadsToNPE() {
        NullToString source = new NullToString();
        // The StringBuffer constructor throws NullPointerException when passed null
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuffer(source, mockConverter), "When toString() returns null, StringBuffer constructor should throw NPE");
    }

    @Test
    void toStringBuffer_ignoresSuppliedNonNullConverter() {
        // Use a distinct mock to prove that the method does not interact with it
        Converter anotherMock = mock(Converter.class);
        String source = "NonNullConverterTest";
        StringBuffer result = StringConversions.toStringBuffer(source, anotherMock);
        assertNotNull(result);
        assertEquals(source, result.toString(), "Result must be independent of the supplied Converter");
        // Verify that the extra mock also had no interactions
        verifyNoInteractions(anotherMock);
    }
}
