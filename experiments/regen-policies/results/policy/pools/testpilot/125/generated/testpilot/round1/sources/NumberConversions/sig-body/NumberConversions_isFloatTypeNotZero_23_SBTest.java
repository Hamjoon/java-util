package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link NumberConversions#isFloatTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isFloatTypeNotZero_23_SBTest {

    @Test
    public void testIsFloatTypeNotZero() {
        // Create a mock Converter that mimics the behavior of converting various objects to Double.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define conversion behavior for a set of representative inputs.
        Mockito.when(mockConverter.convert(Mockito.eq(null), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq(0), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq(0L), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq(0.0f), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq(0.0d), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq("0"), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq("0.0"), Mockito.eq(Double.class))).thenReturn(0.0);
        Mockito.when(mockConverter.convert(Mockito.eq("0.00"), Mockito.eq(Double.class))).thenReturn(0.0);

        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(Double.class))).thenReturn(5.0);
        Mockito.when(mockConverter.convert(Mockito.eq(5L), Mockito.eq(Double.class))).thenReturn(5.0);
        Mockito.when(mockConverter.convert(Mockito.eq(5.0f), Mockito.eq(Double.class))).thenReturn(5.0);
        Mockito.when(mockConverter.convert(Mockito.eq(5.0d), Mockito.eq(Double.class))).thenReturn(5.0);
        Mockito.when(mockConverter.convert(Mockito.eq("5"), Mockito.eq(Double.class))).thenReturn(5.0);
        Mockito.when(mockConverter.convert(Mockito.eq("5.0"), Mockito.eq(Double.class))).thenReturn(5.0);
        Mockito.when(mockConverter.convert(Mockito.eq("-3.14"), Mockito.eq(Double.class))).thenReturn(-3.14);

        // Zero‑valued inputs should yield false.
        assertFalse(NumberConversions.isFloatTypeNotZero(null, mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0, mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0L, mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0f, mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero(0.0d, mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero("0", mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero("0.0", mockConverter));
        assertFalse(NumberConversions.isFloatTypeNotZero("0.00", mockConverter));

        // Non‑zero numeric inputs should yield true.
        assertTrue(NumberConversions.isFloatTypeNotZero(5, mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(5L, mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(5.0f, mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero(5.0d, mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero("5", mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero("5.0", mockConverter));
        assertTrue(NumberConversions.isFloatTypeNotZero("-3.14", mockConverter));
    }
}
