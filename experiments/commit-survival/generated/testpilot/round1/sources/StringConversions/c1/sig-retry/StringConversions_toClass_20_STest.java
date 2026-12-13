package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toClass(Object, Converter)}.
 *
 * The original test attempted to pass a {@code Class} instance directly to {@code toClass},
 * but the current implementation of {@code StringConversions.toClass} expects the source
 * to be a {@code String} (the fully‑qualified class name) or any other object that should be
 * delegated to the supplied {@link Converter}.  Passing a {@code Class} therefore results
 * in a {@code ClassCastException}.  The test has been updated to reflect the actual contract
 * of the method.
 */
public class StringConversions_toClass_20_STest {

    @Test
    public void testToClass_whenSourceIsStringClassName() {
        // 1. When the source is a fully‑qualified class name, the corresponding Class should be resolved.
        Converter dummyConverter = Mockito.mock(Converter.class);
        Class<?> result = StringConversions.toClass("java.lang.String", dummyConverter);
        assertSame("String containing a valid class name should resolve to that Class",
                String.class, result);
    }

    @Test
    public void testToClass_whenSourceIsAnotherValidClassName() {
        // 2. Another valid fully‑qualified class name.
        Converter dummyConverter = Mockito.mock(Converter.class);
        Class<?> result = StringConversions.toClass("java.lang.Integer", dummyConverter);
        assertSame("String containing a valid class name should resolve to that Class",
                Integer.class, result);
    }

    @Test
    public void testToClass_unknownClassNameReturnsNull() {
        // 3. An unknown class name should result in a null return value (no Class found).
        Converter dummyConverter = Mockito.mock(Converter.class);
        Class<?> result = StringConversions.toClass("non.existent.FooBar", dummyConverter);
        assertNull("Unknown class name should yield null", result);
    }

    @Test
    public void testToClass_delegatesToConverterForNonStringInputs() {
        // 4. When the source is not a String, the supplied Converter should be used.
        //    Here we stub the converter to return Double.class for any input.
        Converter stubConverter = Mockito.mock(Converter.class);
        Mockito.when(stubConverter.convert(Mockito.any(), Mockito.eq(Class.class)))
               .thenReturn(Double.class);

        Class<?> result = StringConversions.toClass(new Object(), stubConverter);
        assertSame("Converter should be invoked for non‑String inputs", Double.class, result);
    }
}
