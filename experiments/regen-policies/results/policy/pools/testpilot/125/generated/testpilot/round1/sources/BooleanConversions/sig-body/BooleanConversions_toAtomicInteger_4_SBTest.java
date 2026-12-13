package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

public class BooleanConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value
        AtomicInteger resultTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertEquals("AtomicInteger should contain 1 for Boolean.TRUE", 1, resultTrue.get());

        // Act & Assert – false value
        AtomicInteger resultFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, mockConverter);
        assertEquals("AtomicInteger should contain 0 for Boolean.FALSE", 0, resultFalse.get());

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toAtomicInteger("not a boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑Boolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
