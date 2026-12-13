package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class StringConversions_toClass_20_STest {

    @Test
    public void testToClass() {
        // 1. Passing a Class instance returns the same class
        Class<?> resultClass = StringConversions.toClass(String.class, null);
        assertSame(String.class, resultClass);

        // 2. Passing a fully‑qualified class name string returns the Class object
        Class<?> intClass = StringConversions.toClass("java.lang.Integer", null);
        assertSame(Integer.class, intClass);

        // 3. Passing a primitive name string returns the primitive class
        Class<?> intPrim = StringConversions.toClass("int", null);
        assertSame(int.class, intPrim);

        // 4. When a non‑String source is supplied, the supplied Converter is used.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(Class.class))).thenReturn(Long.class);
        Class<?> converted = StringConversions.toClass(42, mockConverter);
        assertSame(Long.class, converted);
        Mockito.verify(mockConverter).convert(42, Class.class);
    }
}
