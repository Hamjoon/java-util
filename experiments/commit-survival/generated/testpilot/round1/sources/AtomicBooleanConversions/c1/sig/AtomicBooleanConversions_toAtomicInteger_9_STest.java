package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // Boolean true -> AtomicInteger(1)
        AtomicInteger fromBooleanTrue = AtomicBooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromBooleanTrue);
        assertEquals("Boolean.TRUE should convert to 1", 1, fromBooleanTrue.get());

        // Boolean false -> AtomicInteger(0)
        AtomicInteger fromBooleanFalse = AtomicBooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull("Conversion of Boolean.FALSE should not be null", fromBooleanFalse);
        assertEquals("Boolean.FALSE should convert to 0", 0, fromBooleanFalse.get());

        // AtomicBoolean true -> AtomicInteger(1)
        AtomicInteger fromAtomicTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), null);
        assertNotNull("Conversion of AtomicBoolean(true) should not be null", fromAtomicTrue);
        assertEquals("AtomicBoolean(true) should convert to 1", 1, fromAtomicTrue.get());

        // Null input should return null
        AtomicInteger fromNull = AtomicBooleanConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", fromNull);

        // Non‑boolean input delegated to Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("5", Integer.class)).thenReturn(5);
        AtomicInteger fromString = AtomicBooleanConversions.toAtomicInteger("5", mockConverter);
        assertNotNull("Conversion via Converter should not be null", fromString);
        assertEquals("Converter result should be used as AtomicInteger value", 5, fromString.get());
        Mockito.verify(mockConverter).convert("5", Integer.class);
    }
}
