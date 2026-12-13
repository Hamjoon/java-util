package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;

public class BigDecimalConversions_toString_13_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Various BigDecimal inputs and their expected plain‑string results after stripping trailing zeros
        Object[][] data = {
                {"123.4500", "123.45"},
                {"0.0000",    "0"},
                {"1000",      "1000"},
                {"-12.3400", "-12.34"},
                {"1E+3",      "1000"},
                {"-0.00100", "-0.001"}
        };

        // Act & Assert – verify each conversion
        for (Object[] pair : data) {
            String inputStr = (String) pair[0];
            String expected = (String) pair[1];
            BigDecimal input = new BigDecimal(inputStr);
            String result = BigDecimalConversions.toString(input, mockConverter);
            assertEquals("Failed conversion for input: " + inputStr, expected, result);
        }

        // Verify that a non‑BigDecimal argument results in a ClassCastException
        try {
            BigDecimalConversions.toString("not a BigDecimal", mockConverter);
            fail("Expected ClassCastException when passing a non‑BigDecimal object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
