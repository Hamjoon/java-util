package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * Unit tests for {@link StringBufferConversions}.
 *
 * The class under test provides a single static method:
 * <pre>
 *   static String toString(Object from, Converter converter)
 * </pre>
 * The implementation simply returns {@code from.toString()}, completely ignoring the {@code Converter}
 * argument. The test suite therefore focuses on:
 * <ul>
 *   <li>Typical usage with ordinary objects (e.g., {@link StringBuffer}, {@link StringBuilder})</li>
 *   <li>Custom objects that override {@code toString()}</li>
 *   <li>Edge‑cases such as {@code null} arguments</li>
 *   <li>Verification that the {@code Converter} parameter is truly ignored</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are created via their public constructors
 * as required by the problem statement.
 */
public class StringBufferConversionsTest {

    /**
     * Helper method to create a {@link Converter} instance with default options.
     */
    private static Converter createDefaultConverter() {
        // The concrete constructor for ConverterOptions is not shown, but we assume a public no‑arg constructor exists.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /**
     * Typical case – converting a {@link StringBuffer} to its string representation.
     */
    @Test
    public void toString_WithStringBuffer_ReturnsSameContent() {
        StringBuffer sb = new StringBuffer("Hello, World!");
        Converter converter = createDefaultConverter();

        String result = StringBufferConversions.toString(sb, converter);

        assertEquals("Hello, World!", result);
    }

    /**
     * Typical case – converting a {@link StringBuilder} (a different mutable string type) to a string.
     */
    @Test
    public void toString_WithStringBuilder_ReturnsSameContent() {
        StringBuilder sb = new StringBuilder("Builder content");
        Converter converter = createDefaultConverter();

        String result = StringBufferConversions.toString(sb, converter);

        assertEquals("Builder content", result);
    }

    /**
     * Custom object that overrides {@code toString()} – ensures the method under test
     * really delegates to {@code Object.toString()}.
     */
    @Test
    public void toString_WithCustomObject_UsesCustomToString() {
        class Custom {
            @Override
            public String toString() {
                return "CustomString";
            }
        }

        Custom custom = new Custom();
        Converter converter = createDefaultConverter();

        String result = StringBufferConversions.toString(custom, converter);

        assertEquals("CustomString", result);
    }

    /**
     * Passing {@code null} as the {@code from} argument must result in a {@link NullPointerException},
     * because the implementation invokes {@code from.toString()} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void toString_WithNullFrom_ThrowsNullPointerException() {
        Converter converter = createDefaultConverter();

        // This call must throw NPE.
        StringBufferConversions.toString(null, converter);
    }

    /**
     * The {@code Converter} argument is ignored. Supplying {@code null} for it must not affect the outcome.
     */
    @Test
    public void toString_WithNullConverter_IgnoresConverter() {
        StringBuffer sb = new StringBuffer("No converter needed");
        // Pass null as the converter – should still work.
        String result = StringBufferConversions.toString(sb, null);

        assertEquals("No converter needed", result);
    }

    /**
     * Verify that a {@link Converter} with a conversion function that would throw an exception
     * is never consulted by {@code StringBufferConversions.toString}.
     *
     * The test adds a conversion from {@link StringBuffer} to {@link Integer} that deliberately
     * throws. Because {@code toString} does not use the {@code Converter} at all, the exception
     * must not be triggered.
     */
    @Test
    public void toString_WithConverterHavingFailingConversion_DoesNotInvokeConverter() {
        Converter converter = createDefaultConverter();

        // Define a conversion that throws if invoked.
        Convert<Object> explodingConversion = new Convert<Object>() {
            @Override
            public Object convert(Object from) {
                throw new IllegalStateException("Converter should not be called");
            }
        };

        // Register the exploding conversion (source = StringBuffer, target = Integer).
        converter.addConversion(StringBuffer.class, Integer.class, explodingConversion);

        StringBuffer sb = new StringBuffer("Safe content");

        // The method under test must simply return sb.toString() without touching the converter.
        String result = StringBufferConversions.toString(sb, converter);

        assertEquals("Safe content", result);
    }
}
