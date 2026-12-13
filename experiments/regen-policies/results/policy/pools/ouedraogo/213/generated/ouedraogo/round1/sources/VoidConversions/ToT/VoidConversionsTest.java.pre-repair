package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    /**
     * Verify that the utility class cannot be instantiated.
     * The constructor should be private and throw an exception if accessed via reflection.
     */
    @Test
    public void testPrivateConstructor() throws Exception {
        Constructor<VoidConversions> ctor = VoidConversions.class.getDeclaredConstructor();
        assertTrue("Constructor must be private", Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating VoidConversions should throw an IllegalAccessException or InvocationTargetException");
        } catch (Exception ignored) {
            // Expected – the class is not meant to be instantiated.
        }
    }

    /**
     * toNull must always return null, regardless of the supplied source object
     * and regardless of the supplied Converter (including a null Converter).
     */
    @Test
    public void testToNullAlwaysReturnsNull() {
        // Create a real Converter instance (default options) – the implementation of VoidConversions ignores it.
        Converter realConverter = new Converter(new ConverterOptions());

        // Various source objects
        Object[] sources = {null, "string", 123, new Object(), Boolean.TRUE};

        for (Object src : sources) {
            // Using a valid Converter
            assertNull("toNull should return null for source: " + src,
                    VoidConversions.toNull(src, realConverter));

            // Using a null Converter – the method must still return null and not throw NPE
            assertNull("toNull should return null even when converter is null for source: " + src,
                    VoidConversions.toNull(src, null));
        }
    }

    /**
     * toBoolean must always return Boolean.FALSE regardless of the source value
     * and regardless of the supplied Converter (including a null Converter).
     */
    @Test
    public void testToBooleanAlwaysFalse() {
        Converter realConverter = new Converter(new ConverterOptions());

        Object[] sources = {null, "true", "false", Boolean.TRUE, Boolean.FALSE, 0, 1, new Object()};

        for (Object src : sources) {
            // Using a valid Converter
            Boolean result = VoidConversions.toBoolean(src, realConverter);
            assertNotNull("Result should never be null", result);
            assertSame("toBoolean must always return Boolean.FALSE", Boolean.FALSE, result);

            // Using a null Converter
            Boolean resultWithNull = VoidConversions.toBoolean(src, null);
            assertNotNull("Result should never be null even when converter is null", resultWithNull);
            assertSame("toBoolean must always return Boolean.FALSE even with null converter",
                    Boolean.FALSE, resultWithNull);
        }
    }

    /**
     * toCharacter must always return Character.MIN_VALUE regardless of the source value
     * and regardless of the supplied Converter (including a null Converter).
     */
    @Test
    public void testToCharacterAlwaysMinValue() {
        Converter realConverter = new Converter(new ConverterOptions());

        Object[] sources = {null, 'A', "B", 65, new Object(), Boolean.TRUE};

        for (Object src : sources) {
            // Using a valid Converter
            Character result = VoidConversions.toCharacter(src, realConverter);
            assertNotNull("Result should never be null", result);
            assertEquals("toCharacter must always return Character.MIN_VALUE",
                    Character.MIN_VALUE, result.charValue());

            // Using a null Converter
            Character resultWithNull = VoidConversions.toCharacter(src, null);
            assertNotNull("Result should never be null even when converter is null", resultWithNull);
            assertEquals("toCharacter must always return Character.MIN_VALUE even with null converter",
                    Character.MIN_VALUE, resultWithNull.charValue());
        }
    }
}
