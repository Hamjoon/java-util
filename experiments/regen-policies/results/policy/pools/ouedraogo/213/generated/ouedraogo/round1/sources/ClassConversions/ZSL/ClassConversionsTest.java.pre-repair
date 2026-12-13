package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ClassConversionsTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Helper method to create a minimal {@link Converter} instance.
     * The {@code Converter} class requires a {@link ConverterOptions} object.
     */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithRegularClass_ReturnsQualifiedName() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String.class, converter);
        assertEquals("java.lang.String", result);
    }

    @Test
    public void testToString_WithPrimitiveClass_ReturnsPrimitiveName() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(int.class, converter);
        assertEquals("int", result);
    }

    @Test
    public void testToString_WithArrayClass_ReturnsArrayDescriptor() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String[].class, converter);
        // The JVM's internal name for a one‑dimensional String array is "[Ljava.lang.String;"
        assertEquals("[Ljava.lang.String;", result);
    }

    @Test
    public void testToString_WithNullFrom_ThrowsNullPointerException() {
        Converter converter = createConverter();

        thrown.expect(NullPointerException.class);
        ClassConversions.toString(null, converter);
    }

    @Test
    public void testToString_WithNonClassObject_ThrowsClassCastException() {
        Converter converter = createConverter();
        Object notAClass = new Object();

        thrown.expect(ClassCastException.class);
        ClassConversions.toString(notAClass, converter);
    }

    @Test
    public void testToString_WithNullConverter_DoesNotAffectResult() {
        // The converter argument is unused; passing null should still work.
        String result = ClassConversions.toString(Boolean.class, null);
        assertEquals("java.lang.Boolean", result);
    }

    @Test
    public void testPrivateConstructor_IsInaccessibleAndThrowsWhenInvokedReflectively() throws Exception {
        Constructor<ClassConversions> constructor = ClassConversions.class.getDeclaredConstructor();
        // Verify that the constructor is indeed private
        assertTrue("Constructor should be private", Modifier.isPrivate(constructor.getModifiers()));

        // Trying to instantiate via reflection without making it accessible should fail
        try {
            constructor.newInstance();
            fail("Expected IllegalAccessException when invoking private constructor without setAccessible(true)");
        } catch (IllegalAccessException expected) {
            // Expected path
        }

        // If we force accessibility, we can instantiate (even though the class is not meant to be instantiated)
        constructor.setAccessible(true);
        ClassConversions instance = constructor.newInstance();
        assertNotNull("Instance should be created via reflection when accessible", instance);
    }
}
