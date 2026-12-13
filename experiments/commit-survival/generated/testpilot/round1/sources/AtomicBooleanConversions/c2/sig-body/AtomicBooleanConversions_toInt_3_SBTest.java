package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueVal = new AtomicBoolean(true);
        AtomicBoolean falseVal = new AtomicBoolean(false);

        // Act
        Integer resultTrue = AtomicBooleanConversions.toInt(trueVal, mockConverter);
        Integer resultFalse = AtomicBooleanConversions.toInt(falseVal, mockConverter);

        // Assert normal behavior
        assertEquals(Integer.valueOf(1), resultTrue);
        assertEquals(Integer.valueOf(0), resultFalse);

        // Assert that a null source throws NullPointerException
        try {
            AtomicBooleanConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Assert that an incompatible type throws ClassCastException
        try {
            AtomicBooleanConversions.toInt("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when source is not an AtomicBoolean");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
