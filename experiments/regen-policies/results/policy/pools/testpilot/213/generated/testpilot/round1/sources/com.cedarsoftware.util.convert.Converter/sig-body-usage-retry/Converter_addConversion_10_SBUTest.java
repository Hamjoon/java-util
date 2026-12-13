package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_10_SBUTest {

    /** Simple target type used for the custom conversion. */
    public static class MyType {
        private final String value;
        public MyType(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance for the test.
        Converter converter = new Converter();

        // --------------------------------------------------------------------
        // 1. Register a conversion from String -> MyType that stores the raw string.
        // --------------------------------------------------------------------
        Convert<MyType> firstConversion = (from, conv) -> new MyType((String) from);
        Convert<?> previous = converter.addConversion(String.class, MyType.class, firstConversion);
        // No previous conversion should exist for this pair.
        assertNull("There should be no previous conversion for a fresh pair", previous);

        // Verify that the newly registered conversion is used by Converter.convert(...)
        MyType result1 = converter.convert("hello", MyType.class);
        assertNotNull("Result of conversion must not be null", result1);
        assertEquals("The value stored should be the original string", "hello", result1.getValue());

        // --------------------------------------------------------------------
        // 2. Register a second conversion for the same source/target that
        //    transforms the string to upper‑case before creating MyType.
        // --------------------------------------------------------------------
        Convert<MyType> secondConversion = (from, conv) -> new MyType(((String) from).toUpperCase());
        Convert<?> returnedPrevious = converter.addConversion(String.class, MyType.class, secondConversion);

        // The method should return the first conversion we added earlier.
        assertNotNull("addConversion must return the previous conversion when overwriting", returnedPrevious);
        assertSame("Returned previous conversion should be the first one we registered",
                firstConversion, returnedPrevious);

        // Verify that the new conversion is now in effect.
        MyType result2 = converter.convert("world", MyType.class);
        assertNotNull("Result of second conversion must not be null", result2);
        assertEquals("The value should be upper‑cased by the second conversion", "WORLD", result2.getValue());

        // --------------------------------------------------------------------
        // 3. Verify that primitive types are automatically boxed to their wrapper
        //    equivalents.  Use int -> Integer as a dummy pair (no real conversion
        //    needed – we just check that the method does not throw and returns null).
        // --------------------------------------------------------------------
        Convert<Integer> dummy = (from, conv) -> (Integer) from;
        Convert<?> primitiveResult = converter.addConversion(int.class, Integer.class, dummy);
        // No previous conversion for this primitive‑wrapper pair, so null is expected.
        assertNull("Primitive source/target should be boxed and behave like any other pair", primitiveResult);
    }
}
