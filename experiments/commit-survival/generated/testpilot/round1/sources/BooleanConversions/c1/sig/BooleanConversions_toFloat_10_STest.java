package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toFloat(Object, Converter)}.
 */
public class BooleanConversions_toFloat_10_STest {

    @Test
    public void testToFloat() {
        // Create a mock Converter – the BooleanConversions implementation does not need it for the
        // simple cases we are testing, but the method signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Boolean true → 1.0f
        Float fromTrue = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        assertNotNull("Result for Boolean.TRUE should not be null", fromTrue);
        assertEquals("Boolean.TRUE should convert to 1.0f", Float.valueOf(1.0f), fromTrue);

        // 2. Boolean false → 0.0f
        Float fromFalse = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertNotNull("Result for Boolean.FALSE should not be null", fromFalse);
        assertEquals("Boolean.FALSE should convert to 0.0f", Float.valueOf(0.0f), fromFalse);

        // 3. Numeric value (Integer) → same numeric value as float
        Integer intValue = 42;
        Float fromInt = BooleanConversions.toFloat(intValue, mockConverter);
        assertNotNull("Result for Integer should not be null", fromInt);
        assertEquals("Integer 42 should convert to 42.0f", Float.valueOf(42.0f), fromInt);

        // 4. Numeric value (Double) → same numeric value as float
        Double doubleValue = 3.14159;
        Float fromDouble = BooleanConversions.toFloat(doubleValue, mockConverter);
        assertNotNull("Result for Double should not be null", fromDouble);
        // Use a matcher with tolerance because of floating‑point rounding.
        assertThat("Double 3.14159 should convert to approximately 3.14159f",
                fromDouble, closeTo(3.14159f, 0.00001f));

        // 5. String that represents a number → parsed as float
        String numericString = "2.5";
        Float fromString = BooleanConversions.toFloat(numericString, mockConverter);
        assertNotNull("Result for numeric String should not be null", fromString);
        assertEquals("String \"2.5\" should convert to 2.5f", Float.valueOf(2.5f), fromString);
    }
}
