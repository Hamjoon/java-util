package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        Double trueResult = AtomicBooleanConversions.toDouble(trueBool, mockConverter);
        Double falseResult = AtomicBooleanConversions.toDouble(falseBool, mockConverter);

        // Assert
        assertEquals(Double.valueOf(1.0), trueResult);
        assertEquals(Double.valueOf(0.0), falseResult);

        // Verify that a non‑AtomicBoolean argument causes a ClassCastException
        try {
            AtomicBooleanConversions.toDouble("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
