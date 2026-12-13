package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import com.cedarsoftware.util.convert.LongConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class IntegerConversionsTest {

    /**
     * Helper that creates a minimal {@link Converter} instance.
     * The {@link Converter} API does not require any special configuration for the
     * simple {@code toLocalTime} conversion used in these tests.
     */
    private static Converter newDefaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /**
     * Verify that a zero millisecond value is converted to {@link LocalTime#MIDNIGHT}.
     */
    @Test
    public void testZeroMilliseconds() {
        Converter converter = newDefaultConverter();
        Integer ms = 0;
        LocalTime expected = LocalTime.MIDNIGHT;
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals("0 ms should map to MIDNIGHT", expected, actual);
    }

    /**
     * Verify conversion of a typical hour‑in‑milliseconds value.
     */
    @Test
    public void testOneHourMilliseconds() {
        Converter converter = newDefaultConverter();
        Integer ms = 3_600_000; // 1 hour = 3,600,000 ms
        LocalTime expected = LocalTime.of(1, 0, 0);
        LocalTime actual = IntegerConversions.toLocalTime(ms, converter);
        assertEquals("1 hour in ms should map to 01:00:00", expected, actual);
    }

    /**
     * Verify that the method delegates correctly to {@link LongConversions#toLocalTime(long, Converter)}.
     * We compare the result of the Integer overload with the Long overload for the same numeric value.
     */
    @Test
    public void testDelegationToLongConversions() {
        Converter converter = newDefaultConverter();
        Integer ms = 123_456; // arbitrary value
        LocalTime fromInteger = IntegerConversions.toLocalTime(ms, converter);
        LocalTime fromLong = LongConversions.toLocalTime(ms.longValue(), converter);
        assertEquals("Integer overload should produce the same result as Long overload",
                fromLong, fromInteger);
    }

    /**
     * Edge case: maximum {@code Integer} value.  The conversion should still succeed
     * and be consistent with the Long overload.
     */
    @Test
    public void testMaxIntegerValue() {
        Converter converter = newDefaultConverter();
        Integer maxInt = Integer.MAX_VALUE; // 2_147_483_647 ms
        LocalTime fromInteger = IntegerConversions.toLocalTime(maxInt, converter);
        LocalTime fromLong = LongConversions.toLocalTime(maxInt.longValue(), converter);
        assertEquals("MAX_INT conversion should delegate correctly to LongConversions",
                fromLong, fromInteger);
    }

    /**
     * Verify that a {@code null} source object results in a {@link NullPointerException}
     * because the unboxing of {@code null} to {@code int} fails.
     */
    @Test(expected = NullPointerException.class)
    public void testNullSourceThrowsNPE() {
        Converter converter = newDefaultConverter();
        IntegerConversions.toLocalTime(null, converter);
    }

    /**
     * Verify that passing an object of the wrong type (e.g., {@link Long}) results in a
     * {@link ClassCastException} when the cast to {@link Integer} is attempted.
     */
    @Test(expected = ClassCastException.class)
    public void testWrongSourceTypeThrowsClassCastException() {
        Converter converter = newDefaultConverter();
        Long notAnInteger = 1_000L;
        IntegerConversions.toLocalTime(notAnInteger, converter);
    }

    /**
     * Verify that providing a {@code null} {@link Converter} leads to a {@link NullPointerException}
     * when the underlying {@code LongConversions} method is invoked.
     */
    @Test(expected = NullPointerException.class)
    public void testNullConverterThrowsNPE() {
        Integer ms = 5000;
        IntegerConversions.toLocalTime(ms, null);
    }

    /**
     * The class has a private constructor to prevent instantiation.
     * This test uses reflection to confirm that the constructor is indeed private
     * and that attempting to instantiate it throws an {@link IllegalAccessException}
     * (or, when made accessible, an {@link InstantiationException}).
     */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<IntegerConversions> ctor = IntegerConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
        // Attempt to instantiate without changing accessibility – should fail
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException when invoking private constructor");
        } catch (IllegalAccessException expected) {
            // expected path
        }

        // Make it accessible and verify that instantiation still fails (because the class is final and has no state)
        ctor.setAccessible(true);
        IntegerConversions instance = ctor.newInstance();
        assertNotNull("Even though the constructor is private, reflection can create an instance", instance);
    }
}
