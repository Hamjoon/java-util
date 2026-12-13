package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Boolean true should become AtomicInteger(1) without invoking the Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger resultTrue = AtomicBooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertNotNull("Result for Boolean.TRUE must not be null", resultTrue);
        assertEquals("Boolean.TRUE should map to 1", 1, resultTrue.get());
        // verify that the converter was never used for a Boolean input
        Mockito.verifyZeroInteractions(mockConverter);

        // 2. Boolean false should become AtomicInteger(0) without invoking the Converter.
        AtomicInteger resultFalse = AtomicBooleanConversions.toAtomicInteger(Boolean.FALSE, mockConverter);
        assertNotNull("Result for Boolean.FALSE must not be null", resultFalse);
        assertEquals("Boolean.FALSE should map to 0", 0, resultFalse.get());
        // still no interaction
        Mockito.verifyZeroInteractions(mockConverter);

        // 3. Non‑Boolean input should be delegated to the supplied Converter.
        //    The mock will return an Integer value that we expect to be wrapped.
        Integer expectedInt = 42;
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class))).thenReturn(expectedInt);

        Object nonBoolean = "any non‑boolean value";
        AtomicInteger resultFromConverter = AtomicBooleanConversions.toAtomicInteger(nonBoolean, mockConverter);
        assertNotNull("Result for non‑boolean input must not be null", resultFromConverter);
        assertEquals("Result should wrap the Integer returned by the Converter", expectedInt.intValue(),
                resultFromConverter.get());

        // Verify that the converter was called exactly once with the supplied object and target type Integer.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(nonBoolean, Integer.class);
    }
}
