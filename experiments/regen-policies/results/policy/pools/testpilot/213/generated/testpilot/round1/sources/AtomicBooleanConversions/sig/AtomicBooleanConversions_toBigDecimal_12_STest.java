package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toBigDecimal(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // ----- 1. Conversion of AtomicBoolean true -> BigDecimal.ONE -----
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueAtomic, null);
        assertEquals("AtomicBoolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);

        // ----- 2. Conversion of AtomicBoolean false -> BigDecimal.ZERO -----
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseAtomic, null);
        assertEquals("AtomicBoolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);

        // ----- 3. Delegation to Converter for non‑AtomicBoolean values -----
        // Create a mock Converter that knows how to convert a String to BigDecimal
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "12345.6789";
        BigDecimal expected = new BigDecimal(source);
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(expected);

        BigDecimal resultDelegated = AtomicBooleanConversions.toBigDecimal(source, mockConverter);
        assertEquals("Non‑AtomicBoolean value should be delegated to the Converter", expected, resultDelegated);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigDecimal.class);
    }
}
