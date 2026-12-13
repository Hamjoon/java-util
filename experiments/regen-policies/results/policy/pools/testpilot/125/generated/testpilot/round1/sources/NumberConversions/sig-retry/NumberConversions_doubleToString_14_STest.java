package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_doubleToString_14_STest {

    @Test
    public void testDoubleToString() {
        // Normal double value
        Double d = 123.456;
        String result = NumberConversions.doubleToString(d, null);
        assertEquals(Double.toString(d), result);

        // NaN handling
        Double nan = Double.NaN;
        assertEquals(Double.toString(nan), NumberConversions.doubleToString(nan, null));

        // Positive infinity handling
        Double posInf = Double.POSITIVE_INFINITY;
        assertEquals(Double.toString(posInf), NumberConversions.doubleToString(posInf, null));

        // Negative infinity handling
        Double negInf = Double.NEGATIVE_INFINITY;
        assertEquals(Double.toString(negInf), NumberConversions.doubleToString(negInf, null));

        // Float input should be converted via its double value
        Float f = 78.9f;
        assertEquals(Double.toString(f.doubleValue()), NumberConversions.doubleToString(f, null));

        // Null input should return null (as per typical implementation)
        assertNull(NumberConversions.doubleToString(null, null));

        // Verify that a provided Converter is not used for simple numeric conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        String withConverter = NumberConversions.doubleToString(42.0, mockConverter);
        assertEquals(Double.toString(42.0), withConverter);
        // Updated to the correct Mockito method for verifying no interactions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
