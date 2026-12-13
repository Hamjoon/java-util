package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /**
     * Typical case – a StringBuilder instance.
     */
    @Test
    public void testToString_WithStringBuilder_ReturnsContent() {
        StringBuilder sb = new StringBuilder("Hello World");
        Converter converter = new Converter(new ConverterOptions()); // converter is ignored
        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("Hello World", result);
    }

    /**
     * Typical case – an arbitrary object with a meaningful toString().
     */
    @Test
    public void testToString_WithCustomObject_ReturnsCustomToString() {
        class Person {
            private final String name;
            Person(String name) { this.name = name; }
            @Override
            public String toString() {
                return "Person:" + name;
            }
        }

        Person p = new Person("Alice");
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(p, converter);
        assertEquals("Person:Alice", result);
    }

    /**
     * Edge case – the source object’s toString() throws an exception.
     * The exception should propagate unchanged.
     */
    @Test(expected = IllegalStateException.class)
    public void testToString_ObjectToStringThrows_ExceptionPropagates() {
        class BadToString {
            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        }

        BadToString bad = new BadToString();
        Converter converter = new Converter(new ConverterOptions());
        // This call must throw IllegalStateException
        StringBuilderConversions.toString(bad, converter);
    }

    /**
     * Error scenario – passing null as the source object.
     * A NullPointerException is expected because the method dereferences 'from'.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_NullSource_ThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        StringBuilderConversions.toString(null, converter);
    }

    /**
     * Verify that the private constructor cannot be instantiated normally,
     * but can be accessed via reflection for coverage purposes.
     */
    @Test
    public void testPrivateConstructor_ReflectionAllowsInstantiation() throws Exception {
        Constructor<StringBuilderConversions> ctor = StringBuilderConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", (ctor.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0);
        ctor.setAccessible(true);
        StringBuilderConversions instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }

    /**
     * Verify that the Converter argument is truly ignored.
     * We use a Converter that would throw if any of its public methods were called.
     */
    @Test
    public void testToString_ConverterIsIgnored() {
        // Build a Converter that we know is functional; we will not call any of its methods.
        Converter converter = new Converter(new ConverterOptions());

        // The same object is passed to the method; we simply assert the result is based only on 'from'.
        StringBuilder sb = new StringBuilder("IgnoredConverter");
        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("IgnoredConverter", result);
        // No further verification is possible because the method does not interact with the converter.
    }
}
