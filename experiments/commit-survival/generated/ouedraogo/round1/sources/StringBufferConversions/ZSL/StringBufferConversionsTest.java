package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link StringBufferConversions}.
 *
 * The class under test only contains a single static method
 * {@code toString(Object, Converter)} which simply forwards to {@code Object.toString()}.
 * The tests therefore verify:
 * <ul>
 *   <li>Correct string is returned for a variety of object types.</li>
 *   <li>Null handling – a {@link NullPointerException} is thrown when the source object is {@code null}.</li>
 *   <li>The supplied {@link Converter} is not used (no interaction).</li>
 *   <li>Behaviour when {@code toString()} itself returns {@code null}.</li>
 * </ul>
 *
 * No external library code is exercised beyond the public API of {@link Converter},
 * {@link ConverterOptions}, JUnit 4, Hamcrest and Mockito.
 */
public class StringBufferConversionsTest {

    /** Helper class whose {@code toString()} returns a predictable value. */
    private static class Person {
        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    /** Helper class whose {@code toString()} deliberately returns {@code null}. */
    private static class NullStringObject {
        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Verify that a plain {@link String} instance is returned unchanged.
     */
    @Test
    public void toString_WithString_ReturnsSameString() {
        String source = "Hello, World!";
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(source, converter);
        assertEquals("The string should be returned unchanged", source, result);
    }

    /**
     * Verify that an arbitrary object (here {@link Person}) is correctly converted
     * using its {@code toString()} implementation.
     */
    @Test
    public void toString_WithCustomObject_UsesObjectToString() {
        Person person = new Person("Alice", 30);
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(person, converter);
        assertEquals("Person's toString() should be used", person.toString(), result);
    }

    /**
     * Verify that primitive wrapper types are handled correctly.
     */
    @Test
    public void toString_WithInteger_ReturnsIntegerString() {
        Integer number = 42;
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(number, converter);
        assertEquals("Integer's toString() should be used", "42", result);
    }

    /**
     * Verify that when the source object's {@code toString()} returns {@code null},
     * the method also returns {@code null} (no NPE is thrown by the method itself).
     */
    @Test
    public void toString_WithNullStringFromObject_ReturnsNull() {
        NullStringObject obj = new NullStringObject();
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(obj, converter);
        assertNull("Result should be null when object's toString() returns null", result);
    }

    /**
     * Verify that a {@code null} source object results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void toString_WithNullSource_ThrowsNullPointerException() {
        Converter converter = new Converter(new ConverterOptions());
        StringBufferConversions.toString(null, converter);
    }

    /**
     * Verify that the supplied {@link Converter} is never consulted.
     * We use a Mockito spy to ensure that no methods on the converter are invoked.
     */
    @Test
    public void toString_DoesNotInteractWithConverter() {
        // Create a real Converter instance and wrap it with a Mockito spy.
        Converter realConverter = new Converter(new ConverterOptions());
        Converter spyConverter = Mockito.spy(realConverter);

        String source = "No conversion needed";
        String result = StringBufferConversions.toString(source, spyConverter);

        // The result must be the same as the source string.
        assertEquals(source, result);

        // Verify that no interaction with the converter occurred.
        Mockito.verifyZeroInteractions(spyConverter);
    }

    /**
     * Verify that passing {@code null} as the converter does not affect the outcome.
     * The method does not dereference the converter, so it should work fine.
     */
    @Test
    public void toString_WithNullConverter_ReturnsObjectString() {
        String source = "Just a string";
        // Passing null for the converter parameter.
        String result = StringBufferConversions.toString(source, null);
        assertEquals("Result should be the object's toString() even when converter is null",
                     source, result);
    }
}
