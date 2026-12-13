package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toClass(Object, Converter)}.
 */
public class StringConversions_toClass_20_STest {

    @Test
    public void testToClass() {
        // -----------------------------------------------------------------
        // Set up a mock Converter together with a mock ConverterOptions that
        // supplies a non‑null ClassLoader (required by StringConversions.toClass).
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getClassLoader())
               .thenReturn(Thread.currentThread().getContextClassLoader());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // -----------------------------------------------------------------
        // 1. Convert a String containing a fully‑qualified class name.
        // -----------------------------------------------------------------
        Mockito.when(mockConverter.convert("java.lang.String", Class.class))
               .thenReturn(String.class);

        Class<?> fromString = StringConversions.toClass("java.lang.String", mockConverter);
        assertEquals("Conversion of a class name string should yield the Class object",
                     String.class, fromString);

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter).convert("java.lang.String", Class.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Pass an actual Class instance – the method should return it unchanged
        //    and must not call the converter.
        // -----------------------------------------------------------------
        Mockito.reset(mockConverter);
        // after reset we must re‑stub the getOptions() call
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        Class<?> fromClass = StringConversions.toClass(Integer.class, mockConverter);
        assertEquals("When the source object is already a Class it should be returned unchanged",
                     Integer.class, fromClass);

        // No interaction with the converter should have occurred
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 3. Converter returns null for an unknown class name – the method should
        //    propagate the null result.
        // -----------------------------------------------------------------
        Mockito.when(mockConverter.convert("unknown.Class", Class.class))
               .thenReturn(null);

        Class<?> fromUnknown = StringConversions.toClass("unknown.Class", mockConverter);
        assertNull("If the converter cannot resolve the class name, null should be returned",
                   fromUnknown);
    }
}
