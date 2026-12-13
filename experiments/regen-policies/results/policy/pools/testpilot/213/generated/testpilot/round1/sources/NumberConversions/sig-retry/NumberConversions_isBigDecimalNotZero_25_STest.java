package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class NumberConversions_isBigDecimalNotZero_25_STest {

    @Test
    public void testIsBigDecimalNotZero() {
        // Create a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // Define conversion behavior for specific inputs
        Mockito.when(converter.convert(eq("5"), eq(BigDecimal.class))).thenReturn(new BigDecimal("5"));
        Mockito.when(converter.convert(eq("0"), eq(BigDecimal.class))).thenReturn(BigDecimal.ZERO);
        // Any other conversion attempt returns BigDecimal.ZERO (treated as zero/invalid)
        Mockito.when(converter.convert(any(), eq(BigDecimal.class))).thenReturn(BigDecimal.ZERO);

        // Null input should be considered "zero"
        assertFalse(NumberConversions.isBigDecimalNotZero(null, converter));

        // Direct BigDecimal inputs
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, converter));
        assertFalse(NumberConversions.isBigDecimalNotZero(new BigDecimal("0.00"), converter));
        assertTrue(NumberConversions.isBigDecimalNotZero(new BigDecimal("1.23"), converter));

        // Inputs that require conversion via the mock Converter
        assertTrue(NumberConversions.isBigDecimalNotZero("5", converter));
        assertFalse(NumberConversions.isBigDecimalNotZero("0", converter));

        // Conversion that yields zero should be treated as zero/invalid
        assertFalse(NumberConversions.isBigDecimalNotZero("abc", converter));
    }
}
