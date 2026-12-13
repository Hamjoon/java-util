package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toBigDecimal(Object, Converter)}.
 */
public class BooleanConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // -----------------------------------------------------------------
        // 1) Boolean values must be converted directly, without invoking the
        //    supplied Converter.
        // -----------------------------------------------------------------
        Converter boolConverter = Mockito.mock(Converter.class);

        BigDecimal trueResult = BooleanConversions.toBigDecimal(Boolean.TRUE, boolConverter);
        assertEquals("Boolean TRUE should become BigDecimal.ONE", BigDecimal.ONE, trueResult);

        BigDecimal falseResult = BooleanConversions.toBigDecimal(Boolean.FALSE, boolConverter);
        assertEquals("Boolean FALSE should become BigDecimal.ZERO", BigDecimal.ZERO, falseResult);

        // No interaction with the mock – the conversion is handled internally.
        Mockito.verifyZeroInteractions(boolConverter);

        // -----------------------------------------------------------------
        // 2) Non‑Boolean values must be delegated to the supplied Converter.
        // -----------------------------------------------------------------
        Converter otherConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("7.89");

        // Configure the mock to return the expected value when asked to convert a String.
        Mockito.when(otherConverter.convert("abc", BigDecimal.class)).thenReturn(expected);

        BigDecimal delegatedResult = BooleanConversions.toBigDecimal("abc", otherConverter);
        assertSame("Non‑Boolean input should be delegated to the Converter", expected, delegatedResult);

        // Verify that the Converter was called exactly once with the correct arguments.
        Mockito.verify(otherConverter, Mockito.times(1)).convert("abc", BigDecimal.class);
    }
}
