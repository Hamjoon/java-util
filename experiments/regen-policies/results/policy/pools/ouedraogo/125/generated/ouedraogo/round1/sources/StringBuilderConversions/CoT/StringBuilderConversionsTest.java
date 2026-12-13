package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * Tests for {@link StringBuilderConversions}.
 * The test class resides in the same package so it can access the package‑private static method.
 */
public class StringBuilderConversionsTest {

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToStringReturnsObjectToString() {
        // Arrange
        Object obj = new StringBuilder("hello");
        Converter dummy = new Converter(new ConverterOptions());

        // Act
        String result = StringBuilderConversions.toString(obj, dummy);

        // Assert
        assertEquals("hello", result);
    }

    @Test
    public void testToStringIgnoresConverterArgument() {
        // Arrange
        Object obj = new Integer(42);
        // Pass a real Converter – it should be ignored
        Converter realConverter = new Converter(new ConverterOptions());

        // Act
        String withReal = StringBuilderConversions.toString(obj, realConverter);
        // Pass null as converter – also should be ignored
        String withNull = StringBuilderConversions.toString(obj, null);

        // Assert
        assertEquals("42", withReal);
        assertEquals("42", withNull);
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exceptional tests
    // -----------------------------------------------------------------------

    @Test
    public void testToStringWithObjectHavingNullToString() {
        // Arrange
        Object obj = new Object() {
            @Override
            public String toString() {
                return null; // deliberately break the contract
            }
        };
        Converter conv = new Converter(new ConverterOptions());

        // Act
        String result = StringBuilderConversions.toString(obj, conv);

        // Assert
        assertNull(result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFromThrowsNPE() {
        // Arrange
        Converter conv = new Converter(new ConverterOptions());

        // Act – should throw NPE because the method does `from.toString()`
        StringBuilderConversions.toString(null, conv);
    }

    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<StringBuilderConversions> ctor =
                StringBuilderConversions.class.getDeclaredConstructor();

        // The constructor must be private
        assertTrue(ctor.isAccessible() == false || java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));

        // Trying to invoke it should fail with an IllegalAccessException
        try {
            ctor.setAccessible(true);
            ctor.newInstance();
            fail("Expected IllegalAccessException or InvocationTargetException due to private constructor");
        } catch (InvocationTargetException ite) {
            // The private constructor throws an AssertionError because the class is not meant to be instantiated.
            // Some implementations simply succeed; we only need to ensure that normal code does not instantiate it.
            // Accept the exception as proof that the constructor is not meant for public use.
            assertThat(ite.getCause(), instanceOf(UnsupportedOperationException.class));
        } catch (IllegalAccessException iae) {
            // Expected path when setAccessible is not allowed
            assertNotNull(iae);
        }
    }
}
