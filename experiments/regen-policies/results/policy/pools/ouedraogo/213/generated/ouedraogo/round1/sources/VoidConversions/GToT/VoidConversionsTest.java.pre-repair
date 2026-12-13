package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.junit.Before;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class VoidConversionsTest {

    private Converter dummyConverter;

    @Before
    public void setUp() {
        // The Converter class does not require any special state for these tests.
        // We can safely instantiate it with default options (null) because the
        // VoidConversions methods never use the converter instance.
        dummyConverter = new Converter(null);
    }

    /**
     * Verify that the utility class cannot be instantiated.
     */
    @Test
    public void testPrivateConstructor() throws Exception {
        Constructor<VoidConversions> ctor = VoidConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException or InvocationTargetException when invoking private constructor");
        } catch (Exception ignored) {
            // Expected – the class is not meant to be instantiated.
        }
    }

    /* -------------------------------------------------------
     *  Basic functionality tests (normal use cases)
     * ------------------------------------------------------- */

    @Test
    public void testToNullReturnsNull() {
        Object result = VoidConversions.toNull("any object", dummyConverter);
        assertNull("toNull should always return null", result);
    }

    @Test
    public void testToBooleanReturnsFalse() {
        Boolean result = VoidConversions.toBoolean(123, dummyConverter);
        assertNotNull("toBoolean should never return null", result);
        assertEquals("toBoolean should always return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterReturnsMinValue() {
        Character result = VoidConversions.toCharacter(new Object(), dummyConverter);
        assertNotNull("toCharacter should never return null", result);
        assertEquals("toCharacter should always return Character.MIN_VALUE",
                Character.valueOf(Character.MIN_VALUE), result);
    }

    /* -------------------------------------------------------
     *  Edge‑case tests (null parameters, unusual objects)
     * ------------------------------------------------------- */

    @Test
    public void testToNullWithNullFromAndConverter() {
        Object result = VoidConversions.toNull(null, null);
        assertNull("toNull should return null even when both arguments are null", result);
    }

    @Test
    public void testToBooleanWithNullFromAndConverter() {
        Boolean result = VoidConversions.toBoolean(null, null);
        assertNotNull("toBoolean should still return Boolean.FALSE when arguments are null", result);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterWithNullFromAndConverter() {
        Character result = VoidConversions.toCharacter(null, null);
        assertNotNull("toCharacter should still return Character.MIN_VALUE when arguments are null", result);
        assertEquals(Character.valueOf(Character.MIN_VALUE), result);
    }

    @Test
    public void testToBooleanWithVariousObjectTypes() {
        // Even with a wide range of input objects, the method must always return FALSE.
        Object[] diverseInputs = {
                "string",
                0,
                1L,
                3.14,
                true,
                false,
                new int[]{1,2,3},
                new Object()
        };
        for (Object input : diverseInputs) {
            Boolean result = VoidConversions.toBoolean(input, dummyConverter);
            assertEquals("toBoolean should always return FALSE regardless of input type", Boolean.FALSE, result);
        }
    }

    @Test
    public void testToCharacterWithVariousObjectTypes() {
        // The method should always return the same sentinel character.
        Object[] diverseInputs = {
                "abc",
                42,
                0.0,
                true,
                new Object(),
                new StringBuilder(),
                null
        };
        for (Object input : diverseInputs) {
            Character result = VoidConversions.toCharacter(input, dummyConverter);
            assertEquals("toCharacter should always return MIN_VALUE regardless of input",
                    Character.valueOf(Character.MIN_VALUE), result);
        }
    }
}
