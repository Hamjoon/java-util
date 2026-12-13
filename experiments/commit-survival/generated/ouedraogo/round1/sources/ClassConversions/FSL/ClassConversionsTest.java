package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.lang.reflect.InvocationTargetException;

public class ClassConversionsTest {

    /** Helper that creates a real {@link Converter} instance. */
    private Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the supplied API.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toStringReturnsClassName_ForRegularClass() {
        String result = ClassConversions.toString(String.class, createConverter());
        assertEquals("java.lang.String", result);
    }

    @Test
    public void toStringReturnsClassName_ForPrimitiveClass() {
        String result = ClassConversions.toString(int.class, createConverter());
        assertEquals("int", result);
    }

    @Test
    public void toStringReturnsClassName_ForArrayClass() {
        String result = ClassConversions.toString(int[].class, createConverter());
        // The binary name for an int[] array is "[I"
        assertEquals("[I", result);
    }

    @Test
    public void toStringIgnoresConverterArgument_WhenConverterIsNull() {
        String result = ClassConversions.toString(Boolean.class, null);
        assertEquals("java.lang.Boolean", result);
    }

    @Test(expected = ClassCastException.class)
    public void toStringThrowsClassCastException_WhenFromIsNotAClass() {
        // Passing an Object that is not a Class should cause a ClassCastException.
        ClassConversions.toString(new Object(), createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNullPointerException_WhenFromIsNull() {
        // The method dereferences the cast result, so a null argument leads to NPE.
        ClassConversions.toString(null, createConverter());
    }

    @Test
    public void privateConstructorIsNotInstantiable() throws Exception {
        Constructor<ClassConversions> ctor = ClassConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating a utility class with a private constructor should fail");
        } catch (InvocationTargetException | IllegalAccessException e) {
            // Expected – the constructor is private and throws an exception when forced.
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(IllegalAccessException.class),
                    Matchers.instanceOf(InvocationTargetException.class)
            ));
        }
    }
}
