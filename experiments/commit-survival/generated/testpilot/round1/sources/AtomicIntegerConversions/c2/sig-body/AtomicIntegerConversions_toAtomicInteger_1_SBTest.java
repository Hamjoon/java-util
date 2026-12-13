package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicIntegerConversions_toAtomicInteger_1_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger original = new AtomicInteger(123);

        // Act – successful conversion
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, mockConverter);

        // Assert – a new instance is created with the same value
        assertNotSame("Result should be a new AtomicInteger instance", original, result);
        assertEquals("Result should contain the same int value as the original",
                     original.intValue(), result.intValue());

        // Act & Assert – conversion with an incompatible type should throw ClassCastException
        try {
            AtomicIntegerConversions.toAtomicInteger("not an AtomicInteger", mockConverter);
            fail("Expected ClassCastException when converting a non‑AtomicInteger object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
