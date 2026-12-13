package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toLong(Object, Converter)}.
 */
public class AtomicBooleanConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Case 1: AtomicBoolean true should map to Long 1
        AtomicBoolean trueBool = new AtomicBoolean(true);
        Long resultTrue = AtomicBooleanConversions.toLong(trueBool, mockConverter);
        assertEquals("AtomicBoolean true should convert to Long 1", Long.valueOf(1L), resultTrue);

        // Case 2: AtomicBoolean false should map to Long 0
        AtomicBoolean falseBool = new AtomicBoolean(false);
        Long resultFalse = AtomicBooleanConversions.toLong(falseBool, mockConverter);
        assertEquals("AtomicBoolean false should convert to Long 0", Long.valueOf(0L), resultFalse);
    }
}
