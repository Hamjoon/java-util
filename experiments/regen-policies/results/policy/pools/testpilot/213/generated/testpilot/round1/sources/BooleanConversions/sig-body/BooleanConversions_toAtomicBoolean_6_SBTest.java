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
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert Boolean.TRUE
        AtomicBoolean abTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        // Assert – result is a non‑null AtomicBoolean with the correct value
        assertNotNull("AtomicBoolean should not be null for Boolean.TRUE", abTrue);
        assertTrue("AtomicBoolean should contain true", abTrue.get());

        // Act – convert Boolean.FALSE
        AtomicBoolean abFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        // Assert – result is a non‑null AtomicBoolean with the correct value
        assertNotNull("AtomicBoolean should not be null for Boolean.FALSE", abFalse);
        assertFalse("AtomicBoolean should contain false", abFalse.get());

        // Ensure the two results are distinct objects
        assertNotSame("AtomicBoolean instances for true and false should be different objects", abTrue, abFalse);

        // Verify that a non‑Boolean argument causes a ClassCastException
        try {
            BooleanConversions.toAtomicBoolean("not a boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑Boolean object");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
