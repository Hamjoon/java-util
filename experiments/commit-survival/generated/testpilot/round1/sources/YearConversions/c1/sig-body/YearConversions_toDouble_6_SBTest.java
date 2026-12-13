package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 */
public class YearConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // 1. Direct numeric input (Integer)
        double intResult = YearConversions.toDouble(Integer.valueOf(1999), null);
        assertEquals(1999.0, intResult, 0.0);

        // 2. String representation of a year
        double stringResult = YearConversions.toDouble("2021", null);
        assertEquals(2021.0, stringResult, 0.0);

        // 3. Double input – should be truncated to int then converted to double
        double doubleResult = YearConversions.toDouble(Double.valueOf(2022.75), null);
        assertEquals(2022.0, doubleResult, 0.0);

        // 4. Null input – expected to be treated as zero
        double nullResult = YearConversions.toDouble(null, null);
        assertEquals(0.0, nullResult, 0.0);

        // 5. Verify that a provided Converter is *not* used (toDouble delegates to toInt which does not need it)
        Converter mockConverter = Mockito.mock(Converter.class);
        double mockResult = YearConversions.toDouble("1980", mockConverter);
        assertEquals(1980.0, mockResult, 0.0);
        Mockito.verifyNoInteractions(mockConverter);
    }
}
