package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link StringBuilderConversions}.
 *
 * The class under test only contains a single static method:
 * <pre>
 * static String toString(Object from, Converter converter)
 * </pre>
 * The method simply delegates to {@code from.toString()} and does not use the {@code Converter}
 * argument.  The tests therefore focus on normal behaviour, the fact that the converter is ignored,
 * and all relevant edge‑case / exception scenarios.
 */
public class StringBuilderConversionsTest {

    /*** 1.  Normal functionality – the method returns the same value as Object.toString() ***/
    @Test
    public void testToStringReturnsObjectString() {
        // StringBuilder overrides toString()
        StringBuilder sb = new StringBuilder("hello");
        String result = StringBuilderConversions.toString(sb, new Converter(new ConverterOptions()));
        assertEquals("hello", result);

        // Integer overrides toString()
        Integer i = 42;
        result = StringBuilderConversions.toString(i, new Converter(new ConverterOptions()));
        assertEquals("42", result);
    }

    /*** 2.  The Converter argument is ignored – passing null must not affect the outcome ***/
    @Test
    public void testToStringIgnoresConverter() {
        StringBuilder sb = new StringBuilder("world");
        String result = StringBuilderConversions.toString(sb, null);
        assertEquals("world", result);
    }

    /*** 3.  Passing a null 'from' argument should throw NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        StringBuilderConversions.toString(null, new Converter(new ConverterOptions()));
    }

    /*** 4.  Passing a null Converter does NOT cause an exception (converter is unused) ***/
    @Test
    public void testToStringWithNullConverterReturnsObjectString() {
        Integer i = 7;
        String result = StringBuilderConversions.toString(i, null);
        assertEquals("7", result);
    }

    /*** 5.  An object whose toString() returns null – the method should propagate the null ***/
    @Test
    public void testToStringWithObjectReturningNull() {
        Object obj = new Object() {
            @Override
            public String toString() {
                return null;
            }
        };
        String result = StringBuilderConversions.toString(obj, new Converter(new ConverterOptions()));
        assertNull(result);
    }

    /*** 6.  An object whose toString() throws a RuntimeException – the exception must propagate ***/
    @Test(expected = IllegalStateException.class)
    public void testToStringWithObjectThrowingException() {
        Object obj = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };
        StringBuilderConversions.toString(obj, new Converter(new ConverterOptions()));
    }

    /*** 7.  Verify that the class cannot be instantiated because its constructor is private ***/
    @Test
    public void testPrivateConstructorIsNotInstantiable() throws Exception {
        Constructor<StringBuilderConversions> ctor = StringBuilderConversions.class.getDeclaredConstructor();
        // The constructor should be private
        assertTrue(Modifier.isPrivate(ctor.getModifiers()));

        // Trying to invoke it without changing accessibility should fail
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException when invoking private constructor");
        } catch (IllegalAccessException expected) {
            // expected path
        }

        // If we forcibly make it accessible, we *can* instantiate – this confirms the
        // constructor exists and is indeed private.
        ctor.setAccessible(true);
        StringBuilderConversions instance = ctor.newInstance();
        assertNotNull(instance);
    }
}
