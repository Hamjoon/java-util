package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – a true AtomicBoolean and a mock Converter (unused)
        AtomicBoolean trueBool = new AtomicBoolean(true);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert true value
        AtomicInteger resultTrue = AtomicBooleanConversions.toAtomicInteger(trueBool, mockConverter);

        // Assert – should be 1
        assertEquals("AtomicBoolean true should convert to AtomicInteger 1", 1, resultTrue.get());

        // Arrange – a false AtomicBoolean (converter can be null)
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act – convert false value
        AtomicInteger resultFalse = AtomicBooleanConversions.toAtomicInteger(falseBool, null);

        // Assert – should be 0
        assertEquals("AtomicBoolean false should convert to AtomicInteger 0", 0, resultFalse.get());

        // Verify that passing a non‑AtomicBoolean triggers a ClassCastException
        try {
            AtomicBooleanConversions.toAtomicInteger("not an AtomicBoolean", null);
            fail("Expected ClassCastException when converting a non‑AtomicBoolean");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
