package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringBufferConversionsTest {

    /**
     * Verify that {@code StringBufferConversions.toString} simply returns the result of {@code Object.toString()}
     * for a variety of concrete object types.
     */
    @Test
    public void toStringReturnsObjectToString() {
        Converter converter = new Converter(new ConverterOptions());

        // plain String
        assertEquals("hello", StringBufferConversions.toString("hello", converter));

        // boxed primitive
        assertEquals("123", StringBufferConversions.toString(Integer.valueOf(123), converter));

        // mutable character sequence (StringBuilder)
        StringBuilder sb = new StringBuilder("builder");
        assertEquals("builder", StringBufferConversions.toString(sb, converter));

        // mutable character sequence (StringBuffer)
        StringBuffer sbuf = new StringBuffer("buffer");
        assertEquals("buffer", StringBufferConversions.toString(sbuf, converter));

        // custom object with overridden toString()
        Object custom = new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        };
        assertEquals("custom", StringBufferConversions.toString(custom, converter));
    }

    /**
     * The {@code Converter} argument is deliberately ignored by the implementation.
     * This test ensures that a fully‑initialised {@code Converter} can be supplied
     * without affecting the outcome.
     */
    @Test
    public void converterParameterIsIgnored() {
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString("ignoreMe", converter);
        assertEquals("ignoreMe", result);
    }

    /**
     * Passing {@code null} for the {@code Converter} argument must not cause a failure,
     * because the method never dereferences it.
     */
    @Test
    public void nullConverterIsAccepted() {
        String result = StringBufferConversions.toString("nullConverter", null);
        assertEquals("nullConverter", result);
    }

    /**
     * The method does not guard against a {@code null} source object.
     * A {@code NullPointerException} is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void nullFromThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBufferConversions.toString(null, converter);
    }
}
