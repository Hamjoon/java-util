package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassConversionsTest {

    /** Helper to create a minimal, functional Converter instance. */
    private Converter createConverter() {
        // Converter requires a ConverterOptions instance; using the default constructor.
        return new Converter(new ConverterOptions());
    }

    /** 
     * Verify that toString returns the fully‑qualified class name for a normal class object.
     */
    @Test
    public void testToStringWithRegularClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String.class, converter);
        assertEquals("java.lang.String", result);
    }

    /**
     * Verify that toString works for a primitive class (e.g., int.class).
     */
    @Test
    public void testToStringWithPrimitiveClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(int.class, converter);
        assertEquals("int", result);
    }

    /**
     * The method does not use the Converter argument; passing {@code null}
     * should still produce the correct class name.
     */
    @Test
    public void testToStringWithNullConverter() {
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    /**
     * Passing {@code null} as the {@code from} argument should result in a
     * {@link NullPointerException} because the implementation casts to {@code Class<?>}
     * and then invokes {@code getName()} on the cast value.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFrom() {
        Converter converter = createConverter();
        ClassConversions.toString(null, converter);
    }

    /**
     * Passing an object that is not a {@code Class} instance must cause a
     * {@link ClassCastException}. The method performs an unchecked cast.
     */
    @Test(expected = ClassCastException.class)
    public void testToStringWithNonClassObject() {
        Converter converter = createConverter();
        Object notAClass = new Object();
        ClassConversions.toString(notAClass, converter);
    }

    /**
     * Ensure that the method returns the exact same string as {@code Class#getName()}
     * for a user‑defined class.
     */
    @Test
    public void testToStringMatchesClassGetName() {
        Converter converter = createConverter();
        class LocalTestClass {}
        String expected = LocalTestClass.class.getName();
        String actual = ClassConversions.toString(LocalTestClass.class, converter);
        assertEquals(expected, actual);
    }
}
