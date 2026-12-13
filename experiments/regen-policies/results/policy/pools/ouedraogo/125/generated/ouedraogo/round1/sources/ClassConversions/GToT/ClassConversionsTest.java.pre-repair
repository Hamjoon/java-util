package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ClassConversions}.
 *
 * The suite covers:
 * <ul>
 *   <li>Typical usage – converting a {@code Class} object to its fully‑qualified name.</li>
 *   <li>Edge cases – {@code null} arguments, non‑{@code Class} inputs, array and primitive types,
 *       inner classes, and a {@code null} {@code Converter} (the method does not use it).</li>
 *   <li>Exception handling – ensuring a {@code ClassCastException} is thrown when the {@code from}
 *       argument is not a {@code Class} instance.</li>
 * </ul>
 *
 * No mocking frameworks are used; real {@link Converter} and {@link ConverterOptions}
 * objects are created as required by the public API.
 */
public class ClassConversionsTest {

    /** Helper to create a {@link Converter} instance – the method under test does not use it. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor (as implied by the API contract).
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /* --------------------------------------------------------------------- */
    /* 1. Normal / typical usage                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_returnsClassName_forRegularClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String.class, converter);
        assertEquals("java.lang.String", result);
    }

    @Test
    public void toString_returnsClassName_forPrimitiveClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(int.class, converter);
        assertEquals("int", result);
    }

    @Test
    public void toString_returnsClassName_forArrayClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String[].class, converter);
        assertEquals("[Ljava.lang.String;", result);
    }

    @Test
    public void toString_returnsClassName_forInnerClass() {
        Converter converter = createConverter();
        class LocalInner {}               // local (non‑static) inner class
        String expected = LocalInner.class.getName();
        String result = ClassConversions.toString(LocalInner.class, converter);
        assertEquals(expected, result);
    }

    @Test
    public void toString_ignoresNullConverter_andReturnsClassName() {
        // The converter argument is not used inside the method; passing null should be safe.
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    /* --------------------------------------------------------------------- */
    /* 2. Edge cases – null handling                                         */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void toString_throwsNPE_whenFromIsNull() {
        Converter converter = createConverter();
        // The cast (Class<?>)null triggers a NullPointerException when trying to call getName().
        ClassConversions.toString(null, converter);
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge cases – wrong type (ClassCastException)                       */
    /* --------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void toString_throwsClassCastException_whenFromIsNotClass() {
        Converter converter = createConverter();
        // Pass an object that is not a Class – the explicit cast in the implementation will fail.
        ClassConversions.toString("I am not a Class object", converter);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Additional sanity checks                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_consistentlyReturnsSameResult_forSameClassInstance() {
        Converter converter = createConverter();
        Class<?> cls = java.util.Date.class;
        String first = ClassConversions.toString(cls, converter);
        String second = ClassConversions.toString(cls, converter);
        assertEquals(first, second);
        assertEquals("java.util.Date", first);
    }
}
