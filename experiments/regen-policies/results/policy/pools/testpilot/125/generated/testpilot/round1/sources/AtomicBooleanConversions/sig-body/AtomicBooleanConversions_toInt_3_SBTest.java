package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toInt(Object, Converter)}.
 */
public class AtomicBooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        Integer resultTrue = AtomicBooleanConversions.toInt(trueBool, converter);
        Integer resultFalse = AtomicBooleanConversions.toInt(falseBool, converter);

        // Assert
        assertEquals(Integer.valueOf(1), resultTrue);
        assertEquals(Integer.valueOf(0), resultFalse);

        // Verify that a non‑AtomicBoolean argument results in a ClassCastException
        try {
            AtomicBooleanConversions.toInt("not an AtomicBoolean", converter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
