package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toBoolean(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Boolean} directly to
 * {@code AtomicBooleanConversions.toBoolean}.  The implementation only
 * handles {@link AtomicBoolean} (and {@code null}) directly; all other
 * types are delegated to the supplied {@link Converter}.  Passing a
 * {@code Boolean} therefore caused a {@code ClassCastException}.  The
 * test has been rewritten so that non‑AtomicBoolean values are routed
 * through a mock {@code Converter}, which mimics the expected fallback
 * behaviour.
 */
public class AtomicBooleanConversions_toBoolean_7_STest {

    @Test
    public void testToBoolean() {
        // 1. Direct conversion from AtomicBoolean
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        AtomicBoolean atomicFalse = new AtomicBoolean(false);
        assertTrue("AtomicBoolean true should convert to true",
                AtomicBooleanConversions.toBoolean(atomicTrue, null));
        assertFalse("AtomicBoolean false should convert to false",
                AtomicBooleanConversions.toBoolean(atomicFalse, null));

        // 2. Null handling – expected to be false (the typical default for boolean conversion)
        assertFalse("null should convert to false",
                AtomicBooleanConversions.toBoolean(null, null));

        // 3. Fallback conversion using a supplied Converter for Boolean values
        Converter mockConverter = Mockito.mock(Converter.class);
        // Boolean.TRUE -> true
        Mockito.when(mockConverter.convert(Boolean.TRUE, Boolean.class)).thenReturn(Boolean.TRUE);
        // Boolean.FALSE -> false
        Mockito.when(mockConverter.convert(Boolean.FALSE, Boolean.class)).thenReturn(Boolean.FALSE);
        // Some unrelated object -> true (to test generic fallback)
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Boolean.class)).thenReturn(Boolean.TRUE);

        // Verify Boolean.TRUE conversion via fallback
        assertTrue("Fallback conversion of Boolean.TRUE should return true",
                AtomicBooleanConversions.toBoolean(Boolean.TRUE, mockConverter));
        // Verify Boolean.FALSE conversion via fallback
        assertFalse("Fallback conversion of Boolean.FALSE should return false",
                AtomicBooleanConversions.toBoolean(Boolean.FALSE, mockConverter));
        // Verify generic fallback conversion
        boolean converted = AtomicBooleanConversions.toBoolean(unknown, mockConverter);
        assertTrue("Fallback conversion should return true as supplied by mock", converted);

        // Verify that the mock was called with the expected arguments
        Mockito.verify(mockConverter).convert(Boolean.TRUE, Boolean.class);
        Mockito.verify(mockConverter).convert(Boolean.FALSE, Boolean.class);
        Mockito.verify(mockConverter).convert(unknown, Boolean.class);
    }
}
