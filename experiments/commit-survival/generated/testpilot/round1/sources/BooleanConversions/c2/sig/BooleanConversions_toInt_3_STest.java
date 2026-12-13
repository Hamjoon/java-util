package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toInt(Object, Converter)}.
 */
public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // -----------------------------------------------------------------
        // 1. Direct Boolean handling – no Converter needed
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, null));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, null));

        // -----------------------------------------------------------------
        // 2. Numeric values – should be cast to Integer
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(7), BooleanConversions.toInt(7, null));
        assertEquals(Integer.valueOf(-3), BooleanConversions.toInt(-3L, null));

        // -----------------------------------------------------------------
        // 3. String values – common true/false and numeric strings
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt("true", null));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt("false", null));
        assertEquals(Integer.valueOf(5), BooleanConversions.toInt("5", null));

        // -----------------------------------------------------------------
        // 4. Use a mock Converter for a type that BooleanConversions does not
        //    understand directly. The mock should be invoked exactly once.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();

        // Define the mock's behaviour: when asked to convert the custom object
        // to Integer, return a sentinel value (99).
        Mockito.when(mockConverter.convert(customObject, Integer.class)).thenReturn(99);

        // Call the method under test with the mock.
        Integer result = BooleanConversions.toInt(customObject, mockConverter);

        // Verify the result matches the mock's return value.
        assertEquals(Integer.valueOf(99), result);

        // Verify that the mock was called with the expected arguments.
        Mockito.verify(mockConverter).convert(customObject, Integer.class);
    }
}
