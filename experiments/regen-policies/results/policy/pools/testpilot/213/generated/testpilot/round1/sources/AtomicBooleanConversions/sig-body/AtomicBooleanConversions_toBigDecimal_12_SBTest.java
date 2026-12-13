package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toBigDecimal(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true value should map to BigDecimal.ONE
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueFlag, mockConverter);
        assertEquals("AtomicBoolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);

        // Act & Assert: false value should map to BigDecimal.ZERO
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseFlag, mockConverter);
        assertEquals("AtomicBoolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);
    }
}
