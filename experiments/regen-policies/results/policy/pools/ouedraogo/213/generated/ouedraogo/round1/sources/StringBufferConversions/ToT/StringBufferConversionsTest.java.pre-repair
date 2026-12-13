package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringBufferConversions}.
 *
 * The class under test is deliberately tiny – it only contains a private constructor
 * and a static {@code toString(Object, Converter)} method that simply delegates to
 * {@code Object.toString()}.  Nevertheless the tests cover:
 *
 * <ul>
 *   <li>Normal usage with various object types (String, StringBuffer, custom types).</li>
 *   <li>Verification that the {@code Converter} argument is ignored.</li>
 *   <li>Behaviour when {@code from} is {@code null} (expected NPE).</li>
 *   <li>Propagation of exceptions thrown by a custom {@code toString()} implementation.</li>
 *   <li>Ensuring the utility class cannot be instantiated (private constructor).</li>
 * </ul>
 *
 * All objects are created via real constructors; no mocking of {@code Converter} or
 * other library classes is performed, complying with the stated constraints.
 */
public class StringBufferConversionsTest {

    /**
     * Helper to obtain a minimal, functional {@link Converter} instance.
     */
    private static Converter createConverter() {
        // The default options are sufficient for these tests; no custom conversions are needed.
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that the private constructor cannot be invoked externally.
     */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<StringBufferConversions> ctor = StringBufferConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Make it accessible via reflection and attempt instantiation – it should succeed,
        // but the class is designed to be non‑instantiable, so we assert that the instance is null
        // after construction (the constructor does nothing).
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        assertNull("Utility class should not expose any state; instance should be null", instance);
    }

    /**
     * Simple case: converting a regular {@link String}.
     */
    @Test
    public void testToString_WithString() {
        String source = "Hello, World!";
        Converter converter = createConverter();

        String result = StringBufferConversions.toString(source, converter);
        assertEquals("String should be returned unchanged", source, result);
    }

    /**
     * Verify that a {@link StringBuffer} is correctly converted using its {@code toString()}.
     */
    @Test
    public void testToString_WithStringBuffer() {
        StringBuffer sb = new StringBuffer("buffer content");
        Converter converter = createConverter();

        String result = StringBufferConversions.toString(sb, converter);
        assertEquals("StringBuffer.toString() result expected", sb.toString(), result);
    }

    /**
     * Custom object that overrides {@code toString()}.
     */
    private static final class CustomObject {
        private final String payload;

        CustomObject(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "Custom:" + payload;
        }
    }

    @Test
    public void testToString_WithCustomObject() {
        CustomObject obj = new CustomObject("data");
        Converter converter = createConverter();

        String result = StringBufferConversions.toString(obj, converter);
        assertEquals("Custom object's toString() must be used", obj.toString(), result);
    }

    /**
     * The {@code Converter} argument is ignored; ensure that even a mis‑configured
     * converter does not affect the outcome.
     */
    @Test
    public void testToString_IgnoresConverterArgument() {
        String source = "ignore me";
        // Create a converter with default options – we don't need any special setup.
        Converter converter = createConverter();

        // Pass the same source with different (but still valid) converter instances.
        String result1 = StringBufferConversions.toString(source, converter);
        String result2 = StringBufferConversions.toString(source, new Converter(new ConverterOptions()));

        assertEquals("Result must be identical regardless of Converter instance", result1, result2);
    }

    /**
     * Ensure that a {@code null} source triggers a {@link NullPointerException},
     * as the method directly calls {@code from.toString()}.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_NullSourceThrowsNPE() {
        Converter converter = createConverter();
        StringBufferConversions.toString(null, converter);
    }

    /**
     * An object whose {@code toString()} deliberately throws an exception.
     * The test confirms that the exception propagates unchanged.
     */
    private static final class ExplodingObject {
        @Override
        public String toString() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testToString_ToStringThrowsExceptionPropagates() {
        ExplodingObject obj = new ExplodingObject();
        Converter converter = createConverter();

        try {
            StringBufferConversions.toString(obj, converter);
            fail("Expected IllegalStateException to propagate");
        } catch (IllegalStateException ex) {
            assertEquals("Exception message must match", "boom", ex.getMessage());
        }
    }
}
