package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicBooleanConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // AtomicBoolean true should become AtomicLong with value 1
        AtomicLong trueResult = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(true), mockConverter);
        assertNotNull("Result for AtomicBoolean(true) should not be null", trueResult);
        assertEquals("AtomicLong value for AtomicBoolean(true) should be 1", 1L, trueResult.get());

        // AtomicBoolean false should become AtomicLong with value 0
        AtomicLong falseResult = AtomicBooleanConversions.toAtomicLong(new AtomicBoolean(false), mockConverter);
        assertNotNull("Result for AtomicBoolean(false) should not be null", falseResult);
        assertEquals("AtomicLong value for AtomicBoolean(false) should be 0", 0L, falseResult.get());

        // For a non‑AtomicBoolean value the method should delegate to the supplied Converter.
        Integer source = 123;
        AtomicLong expected = new AtomicLong(123L);
        Mockito.when(mockConverter.convert(source, AtomicLong.class)).thenReturn(expected);

        AtomicLong delegatedResult = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        assertSame("Result should be the instance returned by the Converter", expected, delegatedResult);
        Mockito.verify(mockConverter).convert(source, AtomicLong.class);
    }
}
