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
        // Create a mock Converter that safely handles all test inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should be treated as zero → false
        // The method will call the converter for a null value, so we make it return BigDecimal.ZERO
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(BigDecimal.class)))
               .thenReturn(BigDecimal.ZERO);

        // 2. Direct BigDecimal zero → false (no converter needed)
        // 3. Direct non‑zero BigDecimal → true (no converter needed)

        // 4. Non‑BigDecimal value that can be converted to a non‑zero BigDecimal via Converter → true
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(BigDecimal.class)))
               .thenReturn(BigDecimal.valueOf(5));

        // 5. Non‑BigDecimal value that converts to zero → false
        Mockito.when(mockConverter.convert(Mockito.eq(0), Mockito.eq(BigDecimal.class)))
               .thenReturn(BigDecimal.ZERO);

        // 6. Converter throws an exception (e.g., unsupported type) → false
        Mockito.when(mockConverter.convert(Mockito.eq("abc"), Mockito.eq(BigDecimal.class)))
               .thenThrow(new RuntimeException("Conversion not supported"));

        // ---- Assertions ----

        // 1. Null input
        assertFalse(NumberConversions.isBigDecimalNotZero(null, mockConverter));

        // 2. Direct BigDecimal zero
        assertFalse(NumberConversions.isBigDecimalNotZero(BigDecimal.ZERO, null));

        // 3. Direct non‑zero BigDecimal
        assertTrue(NumberConversions.isBigDecimalNotZero(BigDecimal.valueOf(10), null));

        // 4. Convertible non‑zero value
        assertTrue(NumberConversions.isBigDecimalNotZero(5, mockConverter));

        // 5. Convertible zero value
        assertFalse(NumberConversions.isBigDecimalNotZero(0, mockConverter));

        // 6. Conversion exception
        assertFalse(NumberConversions.isBigDecimalNotZero("abc", mockConverter));
    }
}
