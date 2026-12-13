package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringConversions#toClass(Object, Converter)}.
 *
 * The original test attempted to pass a {@code Class} instance directly to {@code toClass},
 * which caused a {@code ClassCastException} because the implementation expects a {@code String}
 * (or a value that can be converted to a {@code String}) as the source.  The test now supplies
 * the fully‑qualified class name as a {@code String}, which matches the contract of the method.
 */
public class StringConversions_toClass_20_STest {

    @Test
    public void testToClass() {
        // 1. Passing a fully‑qualified class name string returns the same Class object.
        Class<?> resultClass = StringConversions.toClass(String.class.getName(), null);
        assertSame("String class should be resolved from its name", String.class, resultClass);

        // 2. Passing a fully‑qualified class name string returns the Class object.
        Class<?> intClass = StringConversions.toClass("java.lang.Integer", null);
        assertSame("Integer class should be resolved from its name", Integer.class, intClass);

        // 3. Passing a primitive name string returns the primitive class.
        Class<?> intPrim = StringConversions.toClass("int", null);
        assertSame("Primitive int class should be resolved from its name", int.class, intPrim);

        // 4. When a non‑String source is supplied, the supplied Converter is used.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(Class.class)))
               .thenReturn(Long.class);
        Class<?> converted = StringConversions.toClass(42, mockConverter);
        assertSame("Converter should supply the resulting Class", Long.class, converted);
        Mockito.verify(mockConverter).convert(42, Class.class);
    }
}
