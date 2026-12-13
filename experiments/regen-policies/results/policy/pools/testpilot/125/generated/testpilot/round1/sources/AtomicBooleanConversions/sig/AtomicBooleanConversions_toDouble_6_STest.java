package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toDouble(Object, Converter)}.
 */
public class AtomicBooleanConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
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

        // --------------------------------------------------------------------
        // 2. Verify delegation to the supplied Converter for non‑AtomicBoolean input
        // --------------------------------------------------------------------
        // Reset the mock so we can set new expectations
        Mockito.reset(mockConverter);

        Integer nonAtomicInput = 5;
        // Stub the mock to return a specific Double when asked to convert the Integer
        Mockito.when(mockConverter.convert(nonAtomicInput, Double.class)).thenReturn(5.5);

        Double delegatedResult = AtomicBooleanConversions.toDouble(nonAtomicInput, mockConverter);
        assertEquals(Double.valueOf(5.5), delegatedResult);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(nonAtomicInput, Double.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
