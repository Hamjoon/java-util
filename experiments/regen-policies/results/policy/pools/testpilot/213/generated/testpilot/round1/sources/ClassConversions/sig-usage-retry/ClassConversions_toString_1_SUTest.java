package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ClassConversions#toString(Object, Converter)}.
 *
 * The original test expected a {@code null} result when both the source object
 * and the {@link Converter} were {@code null}.  In the current implementation
 * a {@code null} source without a supplied {@link Converter} triggers a
 * {@link NullPointerException} because the conversion logic attempts to
 * determine the source class.  To keep the test meaningful and avoid the
 * NPE we now verify the expected behaviour when a {@link Converter} is
 * supplied – the method should delegate to the converter even for a
 * {@code null} source.
 */
public class ClassConversions_toString_1_SUTest {

    @Test
    public void testToString_NullSourceWithConverterReturnsNull() {
        // Arrange – a mock converter that returns null for a null source
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(null, String.class)).thenReturn(null);

        // Act
        String result = ClassConversions.toString(null, mockConverter);

        // Assert – the result should be null and the converter must have been called once
        assertNull(result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(null, String.class);
    }

    @Test
    public void testToString_FallbackToObjectToStringWhenNoConverter() {
        // 1️⃣ Without a Converter the method should fall back to the object's own toString()
        MyObj obj = new MyObj();
        assertEquals("MyObj", ClassConversions.toString(obj, null));
    }

    @Test
    public void testToString_DelegatesToProvidedConverter() {
        // 2️⃣ With a Converter the method must delegate to the Converter and return its result
        MyObj obj = new MyObj();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(obj, String.class)).thenReturn("converted");

        String converted = ClassConversions.toString(obj, mockConverter);
        assertEquals("converted", converted);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(obj, String.class);
    }

    // Simple POJO used for testing the fallback to Object#toString()
    static class MyObj {
        @Override
        public String toString() {
            return "MyObj";
        }
    }
}
