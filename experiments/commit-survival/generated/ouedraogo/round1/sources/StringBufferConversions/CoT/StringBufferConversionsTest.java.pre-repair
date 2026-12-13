package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBufferConversionsTest {

    /*** 1. List of public (accessible) methods ***/
    // The class declares one package‑private static method:
    //   static String toString(Object from, Converter converter)

    /*** 2. Basic functionality test ***/
    @Test
    public void testToStringReturnsObjectToString() {
        // arrange
        Object obj = new StringBuilder("hello");
        Converter converter = new Converter(new ConverterOptions()); // converter is not used

        // act
        String result = StringBufferConversions.toString(obj, converter);

        // assert
        assertEquals("hello", result);
    }

    /*** 3. Edge‑case / exception tests ***/

    // 3.1 Passing a null 'from' argument should throw NPE because the method calls from.toString()
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBufferConversions.toString(null, converter);
    }

    // 3.2 The 'converter' argument is ignored – passing null must not affect the result
    @Test
    public void testToStringWithNullConverter() {
        Object obj = Integer.valueOf(42);
        String result = StringBufferConversions.toString(obj, null);
        assertEquals("42", result);
    }

    // 3.3 An object whose toString() returns null – the method should propagate that null
    private static final class NullToString {
        @Override
        public String toString() {
            return null;
        }
    }

    @Test
    public void testToStringWhenObjectToStringReturnsNull() {
        NullToString obj = new NullToString();
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(obj, converter);
        assertNull(result);
    }

    // 3.4 Empty string representation
    @Test
    public void testToStringWithEmptyString() {
        Object obj = new StringBuilder("");
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(obj, converter);
        assertEquals("", result);
    }

    // 3.5 Verify that the method does not accidentally use the Converter:
    // we create a Converter that would throw if its methods were called.
    private static final class ExplodingConverter extends Converter {
        public ExplodingConverter() {
            super(new ConverterOptions());
        }
        @Override
        public <T> T convert(Object from, Class<T> toType) {
            throw new AssertionError("Converter.convert should not be called");
        }
    }

    @Test
    public void testToStringIgnoresConverterImplementation() {
        Object obj = new StringBuilder("ignored");
        Converter exploding = new ExplodingConverter();

        // Should succeed without invoking any Converter method
        String result = StringBufferConversions.toString(obj, exploding);
        assertEquals("ignored", result);
    }
}
