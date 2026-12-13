package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /**
     * Verify that the private constructor is indeed private and cannot be instantiated
     * via normal means. Reflection is used to ensure the class cannot be instantiated
     * without breaking encapsulation.
     */
    @Test
    public void testPrivateConstructorIsNotAccessible() throws Exception {
        Constructor<StringBuilderConversions> ctor = StringBuilderConversions.class.getDeclaredConstructor();
        // The constructor must be private
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Attempting to make it accessible and instantiate should throw an exception
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Instantiating the utility class should have thrown an exception");
        } catch (Exception e) {
            // Expect an IllegalAccessException or InvocationTargetException wrapping an
            // IllegalAccessException because the class is designed to be non‑instantiable.
            // The exact exception type may vary between JDK versions, so we just
            // assert that something was thrown.
            assertNotNull(e);
        }
    }

    /**
     * The toString method should simply delegate to the object's {@code toString()}
     * implementation, regardless of the supplied {@link Converter}.
     */
    @Test
    public void testToStringReturnsObjectToString() {
        // Prepare a variety of objects with distinct toString() results
        StringBuilder sb = new StringBuilder("builder");
        Integer number = 42;
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customObject";
            }
        };
        char[] chars = new char[]{'a', 'b', 'c'};
        // Note: char[] uses Object#toString which prints a memory address; we use
        // java.util.Arrays to get a predictable representation.
        String charsString = java.util.Arrays.toString(chars);

        // Create a real Converter instance (the method does not use it)
        Converter converter = new Converter(new ConverterOptions());

        assertEquals("builder", StringBuilderConversions.toString(sb, converter));
        assertEquals("42", StringBuilderConversions.toString(number, converter));
        assertEquals("customObject", StringBuilderConversions.toString(custom, converter));
        assertEquals(charsString, StringBuilderConversions.toString(chars, converter));
    }

    /**
     * Verify that the {@code Converter} argument is truly ignored.
     * The test creates a Converter with custom options (if any) and checks that
     * the result is still the object's native {@code toString()} value.
     */
    @Test
    public void testConverterArgumentIsIgnored() {
        String test = "ignoreConverter";
        // Create a Converter with default options – no special conversion logic is added.
        Converter converter = new Converter(new ConverterOptions());

        // The result must be exactly the same as test.toString()
        assertSame(test, test); // sanity check
        assertEquals(test, StringBuilderConversions.toString(test, converter));
    }

    /**
     * Passing {@code null} as the source object should result in a {@link NullPointerException},
     * because the implementation directly calls {@code from.toString()}.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullSourceThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        // This call is expected to throw NPE
        StringBuilderConversions.toString(null, converter);
    }

    /**
     * Ensure that the method behaves correctly when the object's {@code toString()}
     * returns an empty string or {@code null}. The latter case is impossible with a
     * correctly implemented {@code toString()}, but we test a custom class that
     * explicitly returns {@code null} to see the method's handling.
     */
    @Test
    public void testToStringWithEmptyAndNullStrings() {
        class EmptyToString {
            @Override
            public String toString() {
                return "";
            }
        }

        class NullToString {
            @Override
            public String toString() {
                return null;
            }
        }

        Converter converter = new Converter(new ConverterOptions());

        // Empty string should be returned unchanged
        assertEquals("", StringBuilderConversions.toString(new EmptyToString(), converter));

        // When toString() returns null, the method will return null (no NPE)
        assertNull(StringBuilderConversions.toString(new NullToString(), converter));
    }
}
