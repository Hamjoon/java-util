package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter for delegating non‑AtomicBoolean values
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- 1. AtomicBoolean true -> BigDecimal.ONE ----
        AtomicBoolean trueAb = new AtomicBoolean(true);
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueAb, mockConverter);
        assertEquals("AtomicBoolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);

        // ---- 2. AtomicBoolean false -> BigDecimal.ZERO ----
        AtomicBoolean falseAb = new AtomicBoolean(false);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseAb, mockConverter);
        assertEquals("AtomicBoolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);

        // ---- 3. Non‑AtomicBoolean value – delegate to Converter ----
        String source = "123.45";
        BigDecimal expected = new BigDecimal("123.45");
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(expected);

        BigDecimal resultOther = AtomicBooleanConversions.toBigDecimal(source, mockConverter);
        assertSame("Non‑AtomicBoolean should be delegated to the Converter", expected, resultOther);
        Mockito.verify(mockConverter).convert(source, BigDecimal.class);

        // ---- 4. Null input – should return null without invoking the Converter ----
        BigDecimal resultNull = AtomicBooleanConversions.toBigDecimal(null, mockConverter);
        assertNull("Null input should result in null", resultNull);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
