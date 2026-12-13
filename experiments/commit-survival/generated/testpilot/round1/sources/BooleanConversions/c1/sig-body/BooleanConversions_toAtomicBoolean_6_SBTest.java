package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toAtomicBoolean(Object, Converter)}.
 */
public class BooleanConversions_toAtomicBoolean_6_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – a mock Converter (not used by the current implementation)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal Boolean values
        AtomicBoolean trueResult = BooleanConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertTrue("AtomicBoolean should contain true", trueResult.get());

        AtomicBoolean falseResult = BooleanConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        assertFalse("AtomicBoolean should contain false", falseResult.get());

        // Act & Assert – non‑Boolean input should cause a ClassCastException
        try {
            BooleanConversions.toAtomicBoolean("not a Boolean", mockConverter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Act & Assert – null input should cause a NullPointerException
        try {
            BooleanConversions.toAtomicBoolean(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
