package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toClass(Object, Converter)}.
 */
public class StringConversions_toClass_20_STest {

    @Test
    public void testToClass() {
        // 1. When the source object is already a Class, it should be returned unchanged.
        Converter dummyConverter1 = Mockito.mock(Converter.class);
        Class<?> resultFromClass = StringConversions.toClass(String.class, dummyConverter1);
        assertSame("When the source is a Class it should be returned as‑is", String.class, resultFromClass);

        // 2. When the source is a fully‑qualified class name, the corresponding Class should be resolved.
        Converter dummyConverter2 = Mockito.mock(Converter.class);
        Class<?> resultFromString = StringConversions.toClass("java.lang.Integer", dummyConverter2);
        assertSame("String containing a valid class name should resolve to that Class", Integer.class, resultFromString);

        // 3. An unknown class name should result in a null return value (no Class found).
        Converter dummyConverter3 = Mockito.mock(Converter.class);
        Class<?> resultUnknown = StringConversions.toClass("non.existent.FooBar", dummyConverter3);
        assertNull("Unknown class name should yield null", resultUnknown);

        // 4. When the source is not a Class or String, the supplied Converter should be used.
        //    Here we stub the converter to return Double.class for any input.
        Converter stubConverter = Mockito.mock(Converter.class);
        Mockito.when(stubConverter.convert(Mockito.any(), Mockito.eq(Class.class))).thenReturn(Double.class);
        Class<?> resultFromConverter = StringConversions.toClass(new Object(), stubConverter);
        assertSame("Converter should be invoked for non‑String, non‑Class inputs", Double.class, resultFromConverter);
    }
}
