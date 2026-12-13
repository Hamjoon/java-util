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

        // Act & Assert – true value should become 1
        AtomicInteger trueResult = BooleanConversions.toAtomicInteger(Boolean.TRUE, mockConverter);
        assertEquals("AtomicInteger value for Boolean.TRUE should be 1", 1, trueResult.get());

        // Act & Assert – false value should become 0
        AtomicInteger falseResult = BooleanConversions.toAtomicInteger(Boolean.FALSE, mockConverter);
        assertEquals("AtomicInteger value for Boolean.FALSE should be 0", 0, falseResult.get());

        // Act & Assert – null should throw NullPointerException (unboxing a null Boolean)
        try {
            BooleanConversions.toAtomicInteger(null, mockConverter);
            fail("Expected NullPointerException when converting null Boolean");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
