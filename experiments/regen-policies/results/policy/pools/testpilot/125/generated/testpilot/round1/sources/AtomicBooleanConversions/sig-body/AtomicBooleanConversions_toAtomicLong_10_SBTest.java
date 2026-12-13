package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a true AtomicBoolean
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        // Act
        AtomicLong resultTrue = AtomicBooleanConversions.toAtomicLong(trueFlag, null);
        // Assert
        assertNotNull("Result should not be null for true flag", resultTrue);
        assertEquals("AtomicLong value should be 1 when AtomicBoolean is true", 1L, resultTrue.get());

        // Arrange – a false AtomicBoolean
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        // Act
        AtomicLong resultFalse = AtomicBooleanConversions.toAtomicLong(falseFlag, null);
        // Assert
        assertNotNull("Result should not be null for false flag", resultFalse);
        assertEquals("AtomicLong value should be 0 when AtomicBoolean is false", 0L, resultFalse.get());
    }
}
