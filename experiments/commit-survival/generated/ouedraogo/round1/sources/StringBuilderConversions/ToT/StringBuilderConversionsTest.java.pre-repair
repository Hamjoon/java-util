package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /**
     * Verify that the utility class cannot be instantiated via normal means.
     * The only constructor should be private.
     */
    @Test
    public void testPrivateConstructorIsPrivate() throws Exception {
        Constructor<StringBuilderConversions> ctor = StringBuilderConversions.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));

        // The constructor can be made accessible via reflection – this is intentional for testing only.
        ctor.setAccessible(true);
        StringBuilderConversions instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }

    /**
     * Basic happy‑path: a simple object’s {@code toString()} is returned unchanged.
     */
    @Test
    public void testToStringWithSimpleObject() {
        Integer value = 123;
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(value, converter);
        assertEquals("123", result);
    }

    /**
     * Verify that a {@code StringBuilder} is handled correctly – its own {@code toString()}
     * should be returned.
     */
    @Test
    public void testToStringWithStringBuilder() {
        StringBuilder sb = new StringBuilder("test content");
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("test content", result);
    }

    /**
     * The {@code Converter} argument is deliberately ignored by the implementation.
     * This test proves that changing the converter does not affect the outcome.
     */
    @Test
    public void testToStringIgnoresConverterParameter() {
        Object obj = new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        };
        // Any converter instance – its state is irrelevant.
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(obj, converter);
        assertEquals("custom", result);
    }

    /**
     * Passing {@code null} as the source object should result in a {@code NullPointerException},
     * because the method dereferences {@code from}.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBuilderConversions.toString(null, converter);
    }

    /**
     * The method does not use the {@code Converter} argument, therefore a {@code null}
     * converter is acceptable.
     */
    @Test
    public void testToStringWithNullConverterWorks() {
        String source = "hello";
        String result = StringBuilderConversions.toString(source, null);
        assertEquals("hello", result);
    }

    /**
     * Edge case where an object's {@code toString()} deliberately returns {@code null}.
     * The utility method should propagate that {@code null} value.
     */
    @Test
    public void testToStringWhenObjectToStringReturnsNull() {
        Object obj = new Object() {
            @Override
            public String toString() {
                return null;
            }
        };
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBuilderConversions.toString(obj, converter);
        assertNull("Result should be null when object's toString() returns null", result);
    }
}
