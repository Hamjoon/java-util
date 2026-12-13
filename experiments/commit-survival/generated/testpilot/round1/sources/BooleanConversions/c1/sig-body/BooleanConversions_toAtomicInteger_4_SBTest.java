package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – Boolean true should become AtomicInteger with value 1
        AtomicInteger resultTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertEquals("Boolean TRUE should map to 1", 1, resultTrue.get());

        // Act & Assert – Boolean false should become AtomicInteger with value 0
        AtomicInteger resultFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, mockConverter);
        assertEquals("Boolean FALSE should map to 0", 0, resultFalse.get());

        // Act & Assert – null input should throw NullPointerException (unboxing a null Boolean)
        try {
            BooleanConversions.toAtomicInteger(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toAtomicInteger("true", mockConverter);
            fail("Expected ClassCastException when input is not a Boolean");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
