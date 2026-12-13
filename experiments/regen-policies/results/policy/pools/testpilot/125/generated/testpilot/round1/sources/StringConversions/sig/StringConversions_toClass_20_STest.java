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
        // -----------------------------------------------------------------
        // 1. When the source object is already a Class, the method should
        //    return it unchanged and must not invoke the Converter.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Class<?> resultFromClass = StringConversions.toClass(String.class, mockConverter);
        assertSame("When the input is a Class it should be returned as‑is", String.class, resultFromClass);
        // No interaction with the converter for a direct Class input
        Mockito.verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. When the source object is a fully‑qualified class name (String),
        //    the method should resolve it to the corresponding Class and still
        //    avoid calling the Converter.
        // -----------------------------------------------------------------
        Class<?> resultFromString = StringConversions.toClass("java.lang.Integer", mockConverter);
        assertSame("String containing a class name should be resolved to that Class", Integer.class, resultFromString);
        // Still no interaction with the converter
        Mockito.verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 3. For any other object type the method should delegate to the
        //    provided Converter.  We configure the mock to return Double.class
        //    when asked to convert the given object to a Class.
        // -----------------------------------------------------------------
        Object unknown = new Object();
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(unknown, Class.class)).thenReturn(Double.class);

        Class<?> resultFromObject = StringConversions.toClass(unknown, mockConverter);
        assertSame("Converter should be used for non‑String/Class inputs", Double.class, resultFromObject);
        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Class.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
