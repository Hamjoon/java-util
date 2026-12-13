package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    /** Helper to create a minimal Converter instance. */
    private static Converter createConverter() {
        // Converter requires a ConverterOptions instance; assume a default constructor exists.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<VoidConversions> ctor = VoidConversions.class.getDeclaredConstructor();
        // The constructor must be private
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Trying to instantiate without breaking encapsulation should fail
        try {
            ctor.setAccessible(true);
            ctor.newInstance();
            fail("Instantiating VoidConversions via reflection should throw an exception");
        } catch (Exception e) {
            // Expected: either IllegalAccessException, InstantiationException or InvocationTargetException
            // The exact type is not important – we just confirm it cannot be instantiated normally.
            assertNotNull(e);
        }
    }

    @Test
    public void testToNullAlwaysReturnsNull() {
        Converter converter = createConverter();

        // Various source objects, including null
        Object[] sources = { "string", 123, new Object(), null };

        for (Object src : sources) {
            Object result = VoidConversions.toNull(src, converter);
            assertNull("toNull should always return null regardless of input", result);
        }

        // Also verify that a null converter does not affect the outcome
        for (Object src : sources) {
            Object result = VoidConversions.toNull(src, null);
            assertNull("toNull should return null even when converter is null", result);
        }
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse() {
        Converter converter = createConverter();

        Object[] sources = { "true", true, 1, new Object(), null };

        for (Object src : sources) {
            Boolean result = VoidConversions.toBoolean(src, converter);
            assertNotNull("toBoolean should never return null", result);
            assertSame("toBoolean should always return Boolean.FALSE singleton", Boolean.FALSE, result);
        }

        // Null converter case
        for (Object src : sources) {
            Boolean result = VoidConversions.toBoolean(src, null);
            assertSame("toBoolean should still return Boolean.FALSE when converter is null",
                    Boolean.FALSE, result);
        }
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue() {
        Converter converter = createConverter();

        Object[] sources = { "a", 'Z', 65, new Object(), null };

        for (Object src : sources) {
            Character result = VoidConversions.toCharacter(src, converter);
            assertNotNull("toCharacter should never return null", result);
            assertEquals("toCharacter should always return Character.MIN_VALUE",
                    Character.MIN_VALUE, result.charValue());
        }

        // Null converter case
        for (Object src : sources) {
            Character result = VoidConversions.toCharacter(src, null);
            assertEquals("toCharacter should still return MIN_VALUE when converter is null",
                    Character.MIN_VALUE, result.charValue());
        }
    }

    @Test
    public void testClassIsFinal() {
        assertTrue("VoidConversions should be declared final",
                Modifier.isFinal(VoidConversions.class.getModifiers()));
    }
}
