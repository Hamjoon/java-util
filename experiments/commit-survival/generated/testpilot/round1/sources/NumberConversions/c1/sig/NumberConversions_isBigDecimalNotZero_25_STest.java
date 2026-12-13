package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class NumberConversions_isBigDecimalNotZero_25_STest {

    @Test
    public void testIsBigDecimalNotZero() {
        // 1. Null input should be treated as zero → false
        assertFalse(NumberConversions.isBigDecimalNotZero(null, null));

        // 2. Direct BigDecimal zero → false
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, null));

        // 3. Direct non‑zero BigDecimal → true
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.valueOf(10), null));

        // 4. Non‑BigDecimal value that can be converted to a non‑zero BigDecimal via Converter → true
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(BigDecimal.class)))
               .thenReturn(BigDecimal.valueOf(5));
        assertTrue(NumberConversions.isBigDecimalNotZero(5, mockConverter));

        // 5. Non‑BigDecimal value that converts to zero → false
        Mockito.when(mockConverter.convert(Mockito.eq(0), Mockito.eq(BigDecimal.class)))
               .thenReturn(BigDecimal.ZERO);
        assertFalse(NumberConversions.isBigDecimalNotZero(0, mockConverter));

        // 6. Converter throws an exception (e.g., unsupported type) → false
        Mockito.when(mockConverter.convert(Mockito.eq("abc"), Mockito.eq(BigDecimal.class)))
               .thenThrow(new RuntimeException("Conversion not supported"));
        assertFalse(NumberConversions.isBigDecimalNotZero("abc", mockConverter));
    }
}
