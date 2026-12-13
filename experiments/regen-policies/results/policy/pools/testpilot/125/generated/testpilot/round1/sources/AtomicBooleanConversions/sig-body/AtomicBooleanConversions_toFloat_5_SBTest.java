package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toFloat_5_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        Float trueResult = AtomicBooleanConversions.toFloat(trueBool, converter);
        Float falseResult = AtomicBooleanConversions.toFloat(falseBool, converter);

        // Assert
        assertEquals(Float.valueOf(1.0f), trueResult);
        assertEquals(Float.valueOf(0.0f), falseResult);

        // Verify that a non‑AtomicBoolean argument causes a ClassCastException
        try {
            AtomicBooleanConversions.toFloat("not an AtomicBoolean", converter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
