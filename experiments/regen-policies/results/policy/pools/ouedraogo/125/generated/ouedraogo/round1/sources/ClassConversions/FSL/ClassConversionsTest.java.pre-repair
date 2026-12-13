package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ClassConversionsTest {

    /**
     * Verify that the private constructor exists and can be instantiated via reflection.
     * This does not affect the public API but helps achieve full branch coverage.
     */
    @Test
    public void testPrivateConstructorAccessibleViaReflection() throws Exception {
        Constructor<ClassConversions> ctor = ClassConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", (ctor.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0);
        ctor.setAccessible(true);
        ClassConversions instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }

    /**
     * Normal usage: a Class object is supplied and the fully‑qualified name is returned.
     */
    @Test
    public void testToStringWithStandardClass() {
        String result = ClassConversions.toString(String.class, new Converter(new ConverterOptions()));
        assertEquals("java.lang.String", result);
    }

    /**
     * Primitive class names are returned exactly as defined by {@link Class#getName()}.
     */
    @Test
    public void testToStringWithPrimitiveClass() {
        String result = ClassConversions.toString(int.class, null);
        assertEquals("int", result);
    }

    /**
     * Array class names have the JVM internal format.
     */
    @Test
    public void testToStringWithArrayClass() {
        String result = ClassConversions.toString(String[].class, null);
        assertEquals("[Ljava.lang.String;", result);
    }

    /**
     * The {@code converter} argument is not used by the method; passing {@code null}
     * must not cause a failure when the {@code from} argument is valid.
     */
    @Test
    public void testToStringIgnoresConverterArgument() {
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    /**
     * Supplying {@code null} for the {@code from} argument should result in a
     * {@link NullPointerException} because the code dereferences the casted value.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFrom() {
        ClassConversions.toString(null, new Converter(new ConverterOptions()));
    }

    /**
     * Supplying an object that is not a {@code Class} should cause a {@link ClassCastException}
     * when the method attempts to cast it.
     */
    @Test(expected = ClassCastException.class)
    public void testToStringWithNonClassObject() {
        Object notAClass = new Object();
        ClassConversions.toString(notAClass, new Converter(new ConverterOptions()));
    }
}
