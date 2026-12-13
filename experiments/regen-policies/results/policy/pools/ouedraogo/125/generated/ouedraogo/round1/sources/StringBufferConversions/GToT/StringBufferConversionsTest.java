package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class StringBufferConversionsTest {

    /**
     * Helper method to create a minimal Converter instance.
     */
    private static Converter createConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that the basic contract works: the method returns the result of Object.toString().
     */
    @Test
    public void testToStringBasic() {
        String input = "Hello World";
        String result = StringBufferConversions.toString(input, createConverter());
        assertEquals("Hello World", result);
    }

    /**
     * The method does not use the Converter argument, so passing {@code null}
     * should still produce the expected result.
     */
    @Test
    public void testToStringWithNullConverter() {
        Integer input = 42;
        String result = StringBufferConversions.toString(input, null);
        assertEquals("42", result);
    }

    /**
     * When the source object is {@code null}, a {@link NullPointerException}
     * is expected because the implementation calls {@code from.toString()}.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringNullObject() {
        StringBufferConversions.toString(null, createConverter());
    }

    /**
     * Objects that override {@code toString()} with custom logic should have
     * that exact value returned.
     */
    @Test
    public void testToStringCustomObject() {
        class Custom {
            @Override
            public String toString() {
                return "CustomString";
            }
        }
        Custom custom = new Custom();
        String result = StringBufferConversions.toString(custom, createConverter());
        assertEquals("CustomString", result);
    }

    /**
     * An object whose {@code toString()} deliberately returns {@code null}
     * (allowed by the language, though discouraged). The conversion method
     * should faithfully propagate the {@code null} value.
     */
    @Test
    public void testToStringObjectReturningNull() {
        class NullString {
            @Override
            public String toString() {
                return null;
            }
        }
        NullString obj = new NullString();
        String result = StringBufferConversions.toString(obj, createConverter());
        assertNull(result);
    }

    /**
     * Verify that the method works with a wide range of standard types.
     */
    @Test
    public void testToStringVariousTypes() {
        Object[] values = {
                "simple string",
                123,
                45.67,
                true,
                new StringBuilder("builder"),
                new StringBuffer("buffer")
        };
        for (Object value : values) {
            String expected = value.toString();
            String actual = StringBufferConversions.toString(value, createConverter());
            assertEquals("Failed for value: " + value.getClass().getSimpleName(), expected, actual);
        }
    }
}
