package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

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
        assertEquals(1, resultTrue.get());
        assertEquals(0, resultFalse.get());

        // Verify that the converter is not used at all
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
