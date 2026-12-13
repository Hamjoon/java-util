package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class NumberConversions_floatingPointToBigDecimal_20_SBTest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // Numeric values – no Converter needed
        Double d = 123.456;
        assertEquals(BigDecimal.valueOf(d), NumberConversions.floatingPointToBigDecimal(d, null));

        Float f = 78.9f;
        assertEquals(BigDecimal.valueOf(f.doubleValue()), NumberConversions.floatingPointToBigDecimal(f, null));

        Integer i = 42;
        assertEquals(BigDecimal.valueOf(i.doubleValue()), NumberConversions.floatingPointToBigDecimal(i, null));

        // String value – conversion delegated to a Converter (mocked)
        String s = "3.14";
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(s, Double.class)).thenReturn(3.14);
        assertEquals(BigDecimal.valueOf(3.14), NumberConversions.floatingPointToBigDecimal(s, stringConverter));
        Mockito.verify(stringConverter).convert(s, Double.class);

        // Non‑numeric object – conversion delegated to a Converter (mocked)
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Double.class)).thenReturn(9.99);

        BigDecimal result = NumberConversions.floatingPointToBigDecimal(custom, mockConverter);
        assertEquals(BigDecimal.valueOf(9.99), result);
        Mockito.verify(mockConverter).convert(custom, Double.class);
    }
}
