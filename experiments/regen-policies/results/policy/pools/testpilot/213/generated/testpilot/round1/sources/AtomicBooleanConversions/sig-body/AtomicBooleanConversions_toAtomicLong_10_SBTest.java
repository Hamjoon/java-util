package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        AtomicLong resultTrue = AtomicBooleanConversions.toAtomicLong(trueBool, mockConverter);
        AtomicLong resultFalse = AtomicBooleanConversions.toAtomicLong(falseBool, mockConverter);

        // Assert
        assertEquals(new AtomicLong(1), resultTrue);
        assertEquals(new AtomicLong(0), resultFalse);

        // Verify that the converter is not used at all
        Mockito.verifyNoInteractions(mockConverter);
    }
}
