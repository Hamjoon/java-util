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
     * Helper method to create a simple {@link Converter} instance.
     */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToNullAlwaysReturnsNull() {
        Converter converter = createConverter();

        // Various source objects, including null, primitives wrapped, and complex objects
        Object[] sources = {
                null,
                "some string",
                123,
                45.6,
                true,
                new Object(),
                new int[]{1, 2, 3}
        };

        for (Object src : sources) {
            Object result = VoidConversions.toNull(src, converter);
            assertNull("toNull should always return null for source: " + src, result);
        }

        // Also verify that passing a null converter does not change the result
        Object resultWithNullConverter = VoidConversions.toNull("anything", null);
        assertNull("toNull should return null even when Converter is null", resultWithNullConverter);
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse() {
        Converter converter = createConverter();

        // Test with a variety of input types
        Object[] sources = {
                null,
                "true",
                "false",
                "yes",
                "no",
                1,
                0,
                -1,
                true,
                false,
                new Object(),
                new int[]{0, 1}
        };

        for (Object src : sources) {
            Boolean result = VoidConversions.toBoolean(src, converter);
            assertNotNull("toBoolean should never return null for source: " + src, result);
            assertEquals("toBoolean should always return Boolean.FALSE for source: " + src,
                    Boolean.FALSE, result);
        }

        // Verify behaviour when the Converter argument is null
        Boolean resultWithNullConverter = VoidConversions.toBoolean("anything", null);
        assertEquals("toBoolean should return Boolean.FALSE even when Converter is null",
                Boolean.FALSE, resultWithNullConverter);
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue() {
        Converter converter = createConverter();

        // Test with a variety of input objects
        Object[] sources = {
                null,
                "",
                "a",
                "ABC",
                65,
                0,
                -1,
                true,
                false,
                new Object(),
                new char[]{'x', 'y'}
        };

        for (Object src : sources) {
            Character result = VoidConversions.toCharacter(src, converter);
            assertNotNull("toCharacter should never return null for source: " + src, result);
            assertEquals("toCharacter should always return Character.MIN_VALUE for source: " + src,
                    Character.MIN_VALUE, result.charValue());
        }

        // Verify behaviour when the Converter argument is null
        Character resultWithNullConverter = VoidConversions.toCharacter("anything", null);
        assertEquals("toCharacter should return Character.MIN_VALUE even when Converter is null",
                Character.MIN_VALUE, resultWithNullConverter.charValue());
    }

    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<VoidConversions> ctor = VoidConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Attempt to make it accessible and instantiate – should succeed via reflection,
        // but the class is designed to be non‑instantiable, so we assert that the instance
        // is indeed created but the class remains functionally static.
        ctor.setAccessible(true);
        VoidConversions instance = ctor.newInstance();
        assertNotNull("Reflection should allow creation of a VoidConversions instance", instance);
    }
}
