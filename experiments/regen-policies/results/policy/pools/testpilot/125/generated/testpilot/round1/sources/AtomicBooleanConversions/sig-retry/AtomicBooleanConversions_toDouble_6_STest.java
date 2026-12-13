package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toDouble(Object, Converter)}.
 *
 * The current implementation of {@code AtomicBooleanConversions.toDouble} only
 * handles {@link AtomicBoolean} values directly. For any other type it
 * attempts to cast the argument to {@code AtomicBoolean}, which results in a
 * {@link ClassCastException}. Therefore this test verifies the expected
 * behavior for both supported and unsupported input types.
 */
public class AtomicBooleanConversions_toDouble_6_STest {

    @Test
    public void testToDouble_WithAtomicBoolean() {
        // --------------------------------------------------------------------
        // 1. Verify conversion of AtomicBoolean values (true → 1.0, false → 0.0)
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        AtomicBoolean trueAb = new AtomicBoolean(true);
        Double trueResult = AtomicBooleanConversions.toDouble(trueAb, mockConverter);
        assertEquals(Double.valueOf(1.0), trueResult);

        AtomicBoolean falseAb = new AtomicBoolean(false);
        Double falseResult = AtomicBooleanConversions.toDouble(falseAb, mockConverter);
        assertEquals(Double.valueOf(0.0), falseResult);

        // No conversion should have been delegated to the mock for AtomicBoolean inputs
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToDouble_WithNonAtomicBoolean_ShouldThrowClassCastException() {
        // --------------------------------------------------------------------
        // 2. Verify that a non‑AtomicBoolean argument results in a ClassCastException
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer nonAtomicInput = 5;

        try {
            AtomicBooleanConversions.toDouble(nonAtomicInput, mockConverter);
            fail("Expected ClassCastException to be thrown for non‑AtomicBoolean input");
        } catch (ClassCastException e) {
            // expected – verify the exception message mentions AtomicBoolean
            assertTrue(e.getMessage().contains("AtomicBoolean"));
        }

        // The mock should never have been invoked because the method fails before delegation
        Mockito.verifyNoInteractions(mockConverter);
    }
}
