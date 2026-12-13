package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

/**
 * Tests for NumberConversions.floatingPointToBigDecimal(Object, Converter)
 */
public class NumberConversions_floatingPointToBigDecimal_20_SBTest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // Create a mock Converter – the real implementation is not needed for the test,
        // we only need to make sure it returns the expected double when it is called.
        Converter mockConverter = mock(Converter.class);

        // 1. Direct Double input – the method should simply wrap the double in a BigDecimal.
        Double doubleInput = 123.456;
        BigDecimal expectedFromDouble = BigDecimal.valueOf(doubleInput);
        BigDecimal actualFromDouble = NumberConversions.floatingPointToBigDecimal(doubleInput, mockConverter);
        assertEquals("BigDecimal from Double input is incorrect", expectedFromDouble, actualFromDouble);

        // 2. Float input – should be converted to double then to BigDecimal.
        Float floatInput = 78.9f;
        BigDecimal expectedFromFloat = BigDecimal.valueOf(floatInput.doubleValue());
        BigDecimal actualFromFloat = NumberConversions.floatingPointToBigDecimal(floatInput, mockConverter);
        assertEquals("BigDecimal from Float input is incorrect", expectedFromFloat, actualFromFloat);

        // 3. String input – the Converter is expected to turn the String into a Double.
        String stringInput = "45.67";
        when(mockConverter.convert(stringInput, Double.class)).thenReturn(Double.valueOf(stringInput));
        BigDecimal expectedFromString = BigDecimal.valueOf(45.67);
        BigDecimal actualFromString = NumberConversions.floatingPointToBigDecimal(stringInput, mockConverter);
        assertEquals("BigDecimal from String input is incorrect", expectedFromString, actualFromString);
        verify(mockConverter, times(1)).convert(stringInput, Double.class);

        // 4. Custom object input – the Converter will be asked to convert it to Double.
        class MyNumber {}
        MyNumber myNumber = new MyNumber();
        when(mockConverter.convert(myNumber, Double.class)).thenReturn(89.01);
        BigDecimal expectedFromCustom = BigDecimal.valueOf(89.01);
        BigDecimal actualFromCustom = NumberConversions.floatingPointToBigDecimal(myNumber, mockConverter);
        assertEquals("BigDecimal from custom object input is incorrect", expectedFromCustom, actualFromCustom);
        verify(mockConverter, times(1)).convert(myNumber, Double.class);

        // 5. Verify that the returned BigDecimal is a new instance (not the same reference as any cached value)
        assertThat(actualFromDouble, not(sameInstance(expectedFromDouble)));
    }
}
