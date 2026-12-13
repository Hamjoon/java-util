package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        AtomicInteger resultTrue = AtomicBooleanConversions.toAtomicInteger(trueBool, mockConverter);
        AtomicInteger resultFalse = AtomicBooleanConversions.toAtomicInteger(falseBool, mockConverter);

        // Assert
        assertEquals("AtomicInteger value should be 1 when AtomicBoolean is true", 1, resultTrue.get());
        assertEquals("AtomicInteger value should be 0 when AtomicBoolean is false", 0, resultFalse.get());

        // Verify that a non‑AtomicBoolean argument causes a ClassCastException
        try {
            AtomicBooleanConversions.toAtomicInteger("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
