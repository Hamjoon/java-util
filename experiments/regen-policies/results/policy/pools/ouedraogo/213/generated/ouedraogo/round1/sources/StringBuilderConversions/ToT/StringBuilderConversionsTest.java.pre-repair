package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBuilderConversionsTest {

    /**
     * Verify that a regular StringBuilder is correctly converted to its string representation.
     */
    @Test
    public void testToString_WithStringBuilder_ReturnsContent() {
        StringBuilder sb = new StringBuilder("Hello World");
        // The Converter argument is not used by the method; passing a real instance to prove it is ignored.
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("Hello World", result);
    }

    /**
     * Verify that a custom object with a meaningful toString implementation is returned unchanged.
     */
    @Test
    public void testToString_WithCustomObject_ReturnsToStringResult() {
        class Custom {
            private final int id;
            Custom(int id) { this.id = id; }
            @Override
            public String toString() {
                return "Custom#" + id;
            }
        }

        Custom custom = new Custom(42);
        String result = StringBuilderConversions.toString(custom, null);
        assertEquals("Custom#42", result);
    }

    /**
     * Verify that the method tolerates a {@code null} Converter argument.
     */
    @Test
    public void testToString_WithNullConverter_IgnoresConverter() {
        StringBuilder sb = new StringBuilder("No Converter");
        String result = StringBuilderConversions.toString(sb, null);
        assertEquals("No Converter", result);
    }

    /**
     * Verify that passing {@code null} as the source object throws a NullPointerException.
     */
    @Test
    public void testToString_WithNullSource_ThrowsNPE() {
        try {
            StringBuilderConversions.toString(null, null);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }

    /**
     * Verify that if the object's {@code toString()} returns {@code null},
     * the method propagates that {@code null} result.
     */
    @Test
    public void testToString_ToStringReturnsNull_ReturnsNull() {
        class NullToString {
            @Override
            public String toString() {
                return null;
            }
        }

        NullToString obj = new NullToString();
        String result = StringBuilderConversions.toString(obj, null);
        assertNull("Expected null result when object's toString returns null", result);
    }

    /**
     * Verify that an exception thrown from the object's {@code toString()} method
     * propagates out of {@code StringBuilderConversions.toString}.
     */
    @Test
    public void testToString_ToStringThrowsException_PropagatesException() {
        class BadToString {
            @Override
            public String toString() {
                throw new IllegalStateException("Bad toString");
            }
        }

        BadToString obj = new BadToString();
        try {
            StringBuilderConversions.toString(obj, null);
            fail("Expected IllegalStateException to propagate");
        } catch (IllegalStateException e) {
            assertEquals("Bad toString", e.getMessage());
        }
    }

    /**
     * Verify that primitive wrapper types are correctly converted using their default toString().
     */
    @Test
    public void testToString_WithPrimitiveWrapper_ReturnsStringValue() {
        Integer number = 123;
        String result = StringBuilderConversions.toString(number, null);
        assertEquals("123", result);
    }

    /**
     * Verify that passing a mock Converter does not affect the conversion outcome.
     * This uses Mockito to create a mock, ensuring no interaction occurs.
     */
    @Test
    public void testToString_WithMockConverter_IgnoresConverter() {
        StringBuilder sb = new StringBuilder("Mock Test");
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        String result = StringBuilderConversions.toString(sb, mockConverter);
        assertEquals("Mock Test", result);

        // Verify that no methods were called on the mock (the method should not use the converter)
        org.mockito.Mockito.verifyZeroInteractions(mockConverter);
    }

    /**
     * Verify that a large StringBuilder (e.g., >10,000 characters) is handled correctly.
     */
    @Test
    public void testToString_WithLargeStringBuilder_ReturnsCompleteString() {
        int size = 15000;
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append('a');
        }

        String result = StringBuilderConversions.toString(sb, null);
        assertThat(result, both(hasLength(size)).and(equalTo(sb.toString())));
    }
}
