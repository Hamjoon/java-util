package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * Unit tests for {@link StringBufferConversions}.
 *
 * The class only contains a private constructor and a single static method
 * {@code toString(Object, Converter)} that simply delegates to {@code Object.toString()}.
 * The tests therefore verify:
 * <ul>
 *   <li>Correct delegation for a variety of input objects.</li>
 *   <li>Behaviour when the {@code Converter} argument is {@code null}.</li>
 *   <li>That a {@code NullPointerException} is thrown when the source object is {@code null}.</li>
 *   <li>That the private constructor cannot be invoked directly.</li>
 * </ul>
 */
public class StringBufferConversionsTest {

    /** A simple POJO with a custom {@code toString()} implementation. */
    private static final class CustomObject {
        private final String value;
        CustomObject(String value) { this.value = value; }
        @Override
        public String toString() { return "Custom:" + value; }
    }

    /** A POJO whose {@code toString()} deliberately returns {@code null}. */
    private static final class NullToStringObject {
        @Override
        public String toString() { return null; }
    }

    /**
     * Helper that creates a real {@link Converter} instance using default options.
     */
    private static Converter createRealConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void toString_returnsObjectToString_forString() {
        String input = "hello world";
        Converter converter = createRealConverter();
        String result = StringBufferConversions.toString(input, converter);
        assertEquals("The method should return the original string.", input, result);
    }

    @Test
    public void toString_returnsObjectToString_forInteger() {
        Integer input = 42;
        String result = StringBufferConversions.toString(input, null); // null converter is allowed
        assertEquals("Integer.toString() should be returned.", "42", result);
    }

    @Test
    public void toString_returnsObjectToString_forCustomObject() {
        CustomObject input = new CustomObject("test");
        Converter converter = createRealConverter();
        String result = StringBufferConversions.toString(input, converter);
        assertEquals("CustomObject's toString() should be returned.", "Custom:test", result);
    }

    @Test
    public void toString_returnsNull_whenObjectToStringReturnsNull() {
        NullToStringObject input = new NullToStringObject();
        String result = StringBufferConversions.toString(input, createRealConverter());
        assertNull("When the object's toString() returns null, the method should return null.", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_throwsNullPointerException_whenInputIsNull() {
        // The implementation calls from.toString() without a null‑check.
        StringBufferConversions.toString(null, createRealConverter());
    }

    @Test
    public void privateConstructor_isNotInstantiable() throws Exception {
        Constructor<StringBufferConversions> ctor = StringBufferConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private.", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating the utility class should throw an exception.");
        } catch (InvocationTargetException ite) {
            // The private constructor throws no explicit exception, but reflection wraps the
            // IllegalAccessException (or AssertionError) in InvocationTargetException.
            assertThat(ite.getCause(), anyOf(
                    instanceOf(IllegalAccessException.class),
                    instanceOf(AssertionError.class)
            ));
        }
    }
}
