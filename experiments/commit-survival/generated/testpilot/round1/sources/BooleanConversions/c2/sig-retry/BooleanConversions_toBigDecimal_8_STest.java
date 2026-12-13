package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // Boolean true should become BigDecimal.ONE
        BigDecimal trueResult = BooleanConversions.toBigDecimal(Boolean.TRUE, Mockito.mock(Converter.class));
        assertEquals(BigDecimal.ONE, trueResult);

        // Boolean false should become BigDecimal.ZERO
        BigDecimal falseResult = BooleanConversions.toBigDecimal(Boolean.FALSE, Mockito.mock(Converter.class));
        assertEquals(BigDecimal.ZERO, falseResult);

        // Non‑boolean values should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "123.45";
        BigDecimal expected = new BigDecimal("123.45");
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(expected);

        // Use the overload that accepts Object so the String is not cast to Boolean
        BigDecimal delegatedResult = BooleanConversions.toBigDecimal((Object) source, mockConverter);
        assertEquals(expected, delegatedResult);
        Mockito.verify(mockConverter).convert(source, BigDecimal.class);
    }
}
