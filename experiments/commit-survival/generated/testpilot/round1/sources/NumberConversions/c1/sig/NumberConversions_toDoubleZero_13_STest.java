package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 */
public class NumberConversions_toDoubleZero_13_STest {

    @Test
    public void testToDoubleZero() {
        // 1. Null input should yield 0.0 regardless of converter.
        Double nullResult = NumberConversions.toDoubleZero(null, null);
        assertEquals(Double.valueOf(0.0), nullResult);

        // 2. Direct numeric conversion (no converter needed) – Integer should be cast to Double.
        Double intResult = NumberConversions.toDoubleZero(Integer.valueOf(7), null);
        assertEquals(Double.valueOf(7.0), intResult);

        // 3. String conversion via a mocked Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the mock behaviour: when asked to convert the string "2.5" to Double, return 2.5.
        Mockito.when(mockConverter.convert("2.5", Double.class)).thenReturn(2.5);

        Double stringResult = NumberConversions.toDoubleZero("2.5", mockConverter);
        assertEquals(Double.valueOf(2.5), stringResult);

        // Verify that the converter was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert("2.5", Double.class);
    }
}
