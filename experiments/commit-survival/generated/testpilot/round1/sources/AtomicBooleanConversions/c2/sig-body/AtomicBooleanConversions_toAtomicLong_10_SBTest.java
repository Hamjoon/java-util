package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);

        // Act
        AtomicLong resultTrue = AtomicBooleanConversions.toAtomicLong(trueFlag, mockConverter);
        AtomicLong resultFalse = AtomicBooleanConversions.toAtomicLong(falseFlag, mockConverter);

        // Assert
        assertNotNull("Result should not be null for true flag", resultTrue);
        assertNotNull("Result should not be null for false flag", resultFalse);
        assertEquals("AtomicLong value should be 1 when AtomicBoolean is true", 1L, resultTrue.get());
        assertEquals("AtomicLong value should be 0 when AtomicBoolean is false", 0L, resultFalse.get());

        // Ensure new instances are created (not the same object)
        assertNotSame("Each call should return a new AtomicLong instance", resultTrue, resultFalse);
    }
}
