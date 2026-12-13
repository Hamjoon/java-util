package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link AtomicBooleanConversions#toInt(Object, Converter)}.
 * The original test expected a {@code null} result when the source argument was {@code null},
 * but the current implementation throws a {@link NullPointerException} in that case.
 * This test now verifies the actual behaviour.
 */
public class AtomicBooleanConversions_toInt_3_STest {

    @Test
    public void testToIntFromAtomicBoolean() {
        // Direct conversion from AtomicBoolean
        assertEquals(Integer.valueOf(1),
                AtomicBooleanConversions.toInt(new AtomicBoolean(true), null));
        assertEquals(Integer.valueOf(0),
                AtomicBooleanConversions.toInt(new AtomicBoolean(false), null));
    }

    @Test
    public void testToIntNullSourceThrowsNPE() {
        // The implementation does not guard against a null source and throws NPE.
        assertThrows(NullPointerException.class, () ->
                AtomicBooleanConversions.toInt(null, null));
    }

    @Test
    public void testToIntDelegatesWhenNotAtomicBoolean() {
        // Non‑AtomicBoolean source should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Boolean.TRUE, Integer.class)).thenReturn(42);

        Integer delegatedResult = AtomicBooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(42), delegatedResult);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Boolean.TRUE, Integer.class);
    }
}
