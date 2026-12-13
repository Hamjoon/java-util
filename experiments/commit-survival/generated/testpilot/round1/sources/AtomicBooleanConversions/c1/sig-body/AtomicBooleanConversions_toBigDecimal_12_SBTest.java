package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueAtomic, mockConverter);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseAtomic, mockConverter);

        // Assert
        assertEquals(BigDecimal.ONE, resultTrue);
        assertEquals(BigDecimal.ZERO, resultFalse);

        // Verify that a non‑AtomicBoolean argument results in a ClassCastException
        try {
            AtomicBooleanConversions.toBigDecimal("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
