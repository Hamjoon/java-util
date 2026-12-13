package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // a mock Converter is required by the signature but is not used by the implementation
        Converter mockConverter = Mockito.mock(Converter.class);

        // Boolean true → 1
        AtomicInteger fromBooleanTrue = AtomicBooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertNotNull("Conversion of Boolean.TRUE should not be null", fromBooleanTrue);
        assertEquals("Boolean.TRUE should convert to AtomicInteger with value 1", 1, fromBooleanTrue.get());

        // Boolean false → 0
        AtomicInteger fromBooleanFalse = AtomicBooleanConversions.toAtomicInteger(Boolean.FALSE, mockConverter);
        assertNotNull("Conversion of Boolean.FALSE should not be null", fromBooleanFalse);
        assertEquals("Boolean.FALSE should convert to AtomicInteger with value 0", 0, fromBooleanFalse.get());

        // AtomicBoolean true → 1
        AtomicInteger fromAtomicTrue = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(true), mockConverter);
        assertNotNull("Conversion of AtomicBoolean(true) should not be null", fromAtomicTrue);
        assertEquals("AtomicBoolean(true) should convert to AtomicInteger with value 1", 1, fromAtomicTrue.get());

        // AtomicBoolean false → 0
        AtomicInteger fromAtomicFalse = AtomicBooleanConversions.toAtomicInteger(new AtomicBoolean(false), mockConverter);
        assertNotNull("Conversion of AtomicBoolean(false) should not be null", fromAtomicFalse);
        assertEquals("AtomicBoolean(false) should convert to AtomicInteger with value 0", 0, fromAtomicFalse.get());

        // Null input should return null
        assertNull("Conversion of null should return null", AtomicBooleanConversions.toAtomicInteger(null, mockConverter));

        // Unsupported type should throw IllegalArgumentException
        try {
            AtomicBooleanConversions.toAtomicInteger("unsupported", mockConverter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
