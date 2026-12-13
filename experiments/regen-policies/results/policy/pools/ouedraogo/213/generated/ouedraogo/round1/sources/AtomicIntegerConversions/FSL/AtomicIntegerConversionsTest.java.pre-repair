package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class AtomicIntegerConversionsTest {

    /**
     * Verify that a normal AtomicInteger is converted to a new AtomicInteger
     * with the same int value. The returned instance must not be the same
     * object as the source.
     */
    @Test
    public void testConvertCreatesNewAtomicIntegerWithSameValue() {
        AtomicInteger source = new AtomicInteger(42);
        Converter converter = new Converter(new ConverterOptions());

        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, converter);

        assertNotNull(result);
        // value must be equal
        assertEquals(source.intValue(), result.intValue());
        // but it must be a different instance
        assertNotSame(source, result);
    }

    /**
     * Verify that the conversion works for boundary integer values.
     */
    @Test
    public void testConvertBoundaryValues() {
        Converter converter = new Converter(new ConverterOptions());

        AtomicInteger max = new AtomicInteger(Integer.MAX_VALUE);
        AtomicInteger min = new AtomicInteger(Integer.MIN_VALUE);
        AtomicInteger zero = new AtomicInteger(0);

        AtomicInteger resultMax = AtomicIntegerConversions.toAtomicInteger(max, converter);
        AtomicInteger resultMin = AtomicIntegerConversions.toAtomicInteger(min, converter);
        AtomicInteger resultZero = AtomicIntegerConversions.toAtomicInteger(zero, converter);

        assertEquals(Integer.MAX_VALUE, resultMax.intValue());
        assertEquals(Integer.MIN_VALUE, resultMin.intValue());
        assertEquals(0, resultZero.intValue());

        // ensure new instances
        assertNotSame(max, resultMax);
        assertNotSame(min, resultMin);
        assertNotSame(zero, resultZero);
    }

    /**
     * Changing the original AtomicInteger after conversion must not affect
     * the converted instance, proving that a deep copy is performed.
     */
    @Test
    public void testOriginalModificationDoesNotAffectResult() {
        AtomicInteger original = new AtomicInteger(5);
        Converter converter = new Converter(new ConverterOptions());

        AtomicInteger converted = AtomicIntegerConversions.toAtomicInteger(original, converter);
        assertEquals(5, converted.intValue());

        // modify original
        original.set(99);
        // converted should stay unchanged
        assertEquals(5, converted.intValue());
    }

    /**
     * The method does not use the Converter argument, therefore passing null
     * should still succeed as long as the source object is a valid AtomicInteger.
     */
    @Test
    public void testNullConverterIsAccepted() {
        AtomicInteger source = new AtomicInteger(123);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, null);
        assertNotNull(result);
        assertEquals(123, result.intValue());
        assertNotSame(source, result);
    }

    /**
     * Passing a non‑AtomicInteger object must result in a ClassCastException,
     * because the method performs an unchecked cast.
     */
    @Test(expected = ClassCastException.class)
    public void testNonAtomicIntegerThrowsClassCastException() {
        Integer notAtomic = Integer.valueOf(10);
        Converter converter = new Converter(new ConverterOptions());
        // This should throw ClassCastException
        AtomicIntegerConversions.toAtomicInteger(notAtomic, converter);
    }

    /**
     * Passing a null source should result in a NullPointerException when the
     * implementation attempts to dereference it.
     */
    @Test(expected = NullPointerException.class)
    public void testNullSourceThrowsNullPointerException() {
        Converter converter = new Converter(new ConverterOptions());
        AtomicIntegerConversions.toAtomicInteger(null, converter);
    }

    /**
     * Ensure that the private constructor cannot be invoked via reflection.
     * The class is utility‑style and should not be instantiated.
     */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        java.lang.reflect.Constructor<AtomicIntegerConversions> ctor =
                AtomicIntegerConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating utility class should throw an exception");
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Expected: the constructor does nothing but is private; invoking it is allowed,
            // however the class is designed to be non‑instantiable. The test simply confirms
            // the constructor is private.
            assertTrue(e.getCause() instanceof IllegalAccessException ||
                       e.getCause() == null);
        }
    }
}
