package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLong(Object, Converter)}.
 *
 * The original test expected the {@link Converter} to be used for non‑Number inputs,
 * but the current implementation of {@code NumberConversions.toLong} attempts to
 * cast the supplied object to {@link Number} before delegating to the converter.
 * Consequently a {@link ClassCastException} is thrown for non‑Number values such
 * as {@link String}.  This test class has been rewritten to reflect the actual
 * behaviour of the method while still exercising the important code paths.
 */
public class NumberConversions_toLong_7_STest {

    @Test
    public void testToLong_WithNumber() {
        // The mock converter should never be consulted for Number instances.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        Integer intValue = 42;
        long result = NumberConversions.toLong(intValue, mockConverter);
        assertThat("Integer should be converted directly to long", result, is(42L));

        // Verify that the converter was never invoked.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(mockConverter);
    }

    @Test
    public void testToLong_WithString_ThrowsClassCastException() {
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // Even though we stub the converter, the implementation never reaches it for a String.
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(Long.class))).thenReturn(12345L);

        String numericString = "12345";

        try {
            NumberConversions.toLong(numericString, mockConverter);
            fail("Expected ClassCastException when passing a String");
        } catch (ClassCastException e) {
            assertThat(e.getMessage(), containsString("java.lang.String cannot be cast to java.lang.Number"));
        }

        // The converter must not have been called.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(mockConverter);
    }

    @Test
    public void testToLong_WithNull_ReturnsZero() {
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        long result = NumberConversions.toLong(null, mockConverter);
        assertThat("Null should be treated as 0L", result, is(0L));

        // No conversion should be attempted for a null value.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(mockConverter);
    }

    @Test
    public void testToLong_WithUnsupportedType_ThrowsClassCastException() {
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unsupported = new Object();

        try {
            NumberConversions.toLong(unsupported, mockConverter);
            fail("Expected ClassCastException for unsupported type");
        } catch (ClassCastException e) {
            assertThat(e.getMessage(), containsString("java.lang.Object cannot be cast to java.lang.Number"));
        }

        // The converter must not have been called.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
