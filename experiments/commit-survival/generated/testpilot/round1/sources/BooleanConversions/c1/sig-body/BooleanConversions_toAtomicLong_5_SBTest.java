package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

public class BooleanConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value yields 1
        AtomicLong trueResult = BooleanConversions.toAtomicLong(Boolean.TRUE, mockConverter);
        assertEquals(1L, trueResult.get());

        // Act & Assert – false value yields 0
        AtomicLong falseResult = BooleanConversions.toAtomicLong(Boolean.FALSE, mockConverter);
        assertEquals(0L, falseResult.get());

        // Act & Assert – non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toAtomicLong("not a boolean", mockConverter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
