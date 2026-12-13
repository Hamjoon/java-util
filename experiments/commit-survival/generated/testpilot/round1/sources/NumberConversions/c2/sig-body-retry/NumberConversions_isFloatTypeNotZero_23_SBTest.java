package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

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

        // 2. String representations of numbers – use a mocked Converter that parses the string
        Converter mockConverter = Mockito.mock(Converter.class);
        // General answer for any String → Double conversion
        Answer<Double> parseAnswer = invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof String) {
                try {
                    return Double.valueOf((String) arg);
                } catch (NumberFormatException e) {
                    // Treat unparsable strings as zero
                    return 0.0;
                }
            }
            return null;
        };
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(Double.class)))
               .thenAnswer(parseAnswer);

        // Valid numeric strings
        assertThat(NumberConversions.isFloatTypeNotZero("0", mockConverter), Matchers.is(false));
        assertThat(NumberConversions.isFloatTypeNotZero("0.0", mockConverter), Matchers.is(false));
        assertThat(NumberConversions.isFloatTypeNotZero("2.718", mockConverter), Matchers.is(true));
        assertThat(NumberConversions.isFloatTypeNotZero("-1.0", mockConverter), Matchers.is(true));

        // 3. Null input should be treated as zero
        assertThat(NumberConversions.isFloatTypeNotZero(null, null), Matchers.is(false));

        // 4. Non‑numeric input should be treated as zero (conversion fails)
        assertThat(NumberConversions.isFloatTypeNotZero("not a number", mockConverter), Matchers.is(false));

        // 5. Using a mocked Converter to control the conversion result for a custom object
        Object customObj = new Object();
        // First stub – return zero
        Mockito.when(mockConverter.convert(customObj, Double.class)).thenReturn(0.0);
        assertThat(NumberConversions.isFloatTypeNotZero(customObj, mockConverter), Matchers.is(false));

        // Change stub – return a non‑zero value
        Mockito.when(mockConverter.convert(customObj, Double.class)).thenReturn(42.0);
        assertThat(NumberConversions.isFloatTypeNotZero(customObj, mockConverter), Matchers.is(true));

        // Verify that the converter was invoked exactly twice for the custom object
        Mockito.verify(mockConverter, Mockito.times(2)).convert(customObj, Double.class);
    }
}
