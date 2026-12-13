package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#isFloatTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isFloatTypeNotZero_23_SBTest {

    @Test
    public void testIsFloatTypeNotZero() {
        // 1. Direct numeric types without a converter
        assertThat(NumberConversions.isFloatTypeNotZero(0.0, null), Matchers.is(false));
        assertThat(NumberConversions.isFloatTypeNotZero(0.0f, null), Matchers.is(false));
        assertThat(NumberConversions.isFloatTypeNotZero(5.5, null), Matchers.is(true));
        assertThat(NumberConversions.isFloatTypeNotZero(3.14f, null), Matchers.is(true));

        // 2. String representations of numbers
        assertThat(NumberConversions.isFloatTypeNotZero("0", null), Matchers.is(false));
        assertThat(NumberConversions.isFloatTypeNotZero("0.0", null), Matchers.is(false));
        assertThat(NumberConversions.isFloatTypeNotZero("2.718", null), Matchers.is(true));
        assertThat(NumberConversions.isFloatTypeNotZero("-1.0", null), Matchers.is(true));

        // 3. Null input should be treated as zero
        assertThat(NumberConversions.isFloatTypeNotZero(null, null), Matchers.is(false));

        // 4. Non‑numeric input should be treated as zero (conversion fails)
        assertThat(NumberConversions.isFloatTypeNotZero("not a number", null), Matchers.is(false));

        // 5. Using a mocked Converter to control the conversion result
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub conversion for a custom object
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, Double.class)).thenReturn(0.0);
        assertThat(NumberConversions.isFloatTypeNotZero(customObj, mockConverter), Matchers.is(false));

        // Change stub to return a non‑zero value
        Mockito.when(mockConverter.convert(customObj, Double.class)).thenReturn(42.0);
        assertThat(NumberConversions.isFloatTypeNotZero(customObj, mockConverter), Matchers.is(true));

        // Verify that the converter was invoked exactly twice for the custom object
        Mockito.verify(mockConverter, Mockito.times(2)).convert(customObj, Double.class);
    }
}
