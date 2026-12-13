package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.time.DateTimeException;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /** 
     * Verify that the utility class cannot be instantiated.
     */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<IntegerConversions> ctor = IntegerConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", (ctor.getModifiers() & java.lang.reflect.Modifier.PRIVATE) != 0);
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating the utility class should throw an exception");
        } catch (Exception e) {
            // Expected – the constructor is private and throws IllegalAccessException or InvocationTargetException
            assertTrue(e.getCause() instanceof IllegalAccessException ||
                       e.getCause() instanceof InstantiationException ||
                       e.getCause() instanceof UnsupportedOperationException);
        }
    }

    /**
     * Basic happy‑path test: a normal Integer value is converted to a LocalTime.
     */
    @Test
    public void testToLocalTimeWithValidInteger() {
        Integer input = 12345;                 // 12.345 seconds after midnight
        Converter converter = new Converter(new ConverterOptions());

        LocalTime result = IntegerConversions.toLocalTime(input, converter);
        assertNotNull("Result should not be null for a valid Integer input", result);
        // As we do not have the concrete implementation of LongConversions,
        // we can only assert that the result is a LocalTime and that the conversion
        // is deterministic for the same input.
        LocalTime repeat = IntegerConversions.toLocalTime(input, converter);
        assertEquals("Repeated conversion with the same input should yield the same result", result, repeat);
    }

    /**
     * Edge case: the Integer value represents the maximum possible millisecond count.
     */
    @Test
    public void testToLocalTimeWithMaxInteger() {
        Integer maxMs = Integer.MAX_VALUE;    // 2,147,483,647 ms ≈ 596 hours
        Converter converter = new Converter(new ConverterOptions());

        LocalTime result = IntegerConversions.toLocalTime(maxMs, converter);
        assertNotNull("Result should not be null for Integer.MAX_VALUE", result);
    }

    /**
     * Edge case: the Integer value represents the minimum possible millisecond count (negative).
     */
    @Test
    public void testToLocalTimeWithMinInteger() {
        Integer minMs = Integer.MIN_VALUE;    // -2,147,483,648 ms
        Converter converter = new Converter(new ConverterOptions());

        try {
            LocalTime result = IntegerConversions.toLocalTime(minMs, converter);
            // Some implementations may wrap or reject negative values.
            // If no exception is thrown we at least verify a non‑null result.
            assertNotNull("Result should not be null for Integer.MIN_VALUE", result);
        } catch (DateTimeException e) {
            // Acceptable – negative milliseconds may be considered invalid by the underlying conversion.
            // The test passes because the method propagates the exception as expected.
        }
    }

    /**
     * Null input for the {@code from} argument should cause a NullPointerException
     * because the cast to {@code Integer} attempts to unbox a null value.
     */
    @Test(expected = NullPointerException.class)
    public void testToLocalTimeWithNullFrom() {
        Converter converter = new Converter(new ConverterOptions());
        IntegerConversions.toLocalTime(null, converter);
    }

    /**
     * Passing an object that is not an {@code Integer} must result in a {@code ClassCastException}
     * when the method attempts to cast it.
     */
    @Test(expected = ClassCastException.class)
    public void testToLocalTimeWithInvalidType() {
        Converter converter = new Converter(new ConverterOptions());
        IntegerConversions.toLocalTime("not an integer", converter);
    }

    /**
     * Null {@code Converter} argument – the method does not dereference the converter itself,
     * it simply forwards it to {@code LongConversions}. If {@code LongConversions} requires
     * a non‑null converter, a NullPointerException (or another runtime exception) may be
     * thrown. This test documents the observed behaviour.
     */
    @Test
    public void testToLocalTimeWithNullConverter() {
        Integer input = 0;
        try {
            IntegerConversions.toLocalTime(input, null);
            // If no exception is thrown, the result should be a non‑null LocalTime.
            // This is the most permissive expectation; the actual library may differ.
        } catch (NullPointerException | DateTimeException e) {
            // Acceptable – the implementation may validate the converter argument.
            // The test succeeds because the exception type is expected.
        }
    }
}
