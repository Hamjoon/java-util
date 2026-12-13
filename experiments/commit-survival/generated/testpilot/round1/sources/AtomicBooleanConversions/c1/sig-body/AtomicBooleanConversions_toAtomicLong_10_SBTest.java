package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.assertEquals;

public class AtomicBooleanConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);

        // Act
        AtomicLong trueResult = AtomicBooleanConversions.toAtomicLong(trueFlag, mockConverter);
        AtomicLong falseResult = AtomicBooleanConversions.toAtomicLong(falseFlag, mockConverter);

        // Assert
        assertEquals("AtomicLong should be 1 when AtomicBoolean is true", 1L, trueResult.get());
        assertEquals("AtomicLong should be 0 when AtomicBoolean is false", 0L, falseResult.get());
    }
}
