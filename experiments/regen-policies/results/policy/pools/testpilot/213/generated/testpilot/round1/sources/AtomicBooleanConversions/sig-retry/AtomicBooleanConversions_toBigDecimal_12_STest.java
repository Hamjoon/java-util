package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toBigDecimal(Object, Converter)}.
 *
 * The {@code toBigDecimal} method only supports {@link AtomicBoolean} values.
 * For any other type it throws a {@link ClassCastException}.  This test
 * therefore verifies the correct conversion for {@code true} and {@code false}
 * and also confirms that a non‑{@code AtomicBoolean} argument results in the
 * expected exception.
 */
public class AtomicBooleanConversions_toBigDecimal_12_STest {

    @Test
    public void testAtomicBooleanTrueConvertsToBigDecimalOne() {
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(trueAtomic, null);
        assertEquals("AtomicBoolean true should convert to BigDecimal.ONE", BigDecimal.ONE, result);
    }

    @Test
    public void testAtomicBooleanFalseConvertsToBigDecimalZero() {
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(falseAtomic, null);
        assertEquals("AtomicBoolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, result);
    }

    @Test
    public void testNonAtomicBooleanThrowsClassCastException() {
        // Arrange – a mock Converter (its behaviour is irrelevant because the method
        // should fail before it ever attempts to use it).
        Converter mockConverter = Mockito.mock(Converter.class);
        String nonAtomicSource = "12345.6789";

        // Act & Assert – the method must throw ClassCastException for a non‑AtomicBoolean.
        try {
            AtomicBooleanConversions.toBigDecimal(nonAtomicSource, mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean value");
        } catch (ClassCastException e) {
            // Expected exception – verify the message contains the offending class name.
            assertTrue(e.getMessage().contains("java.lang.String"));
        }

        // Verify that the mock Converter was never invoked.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
