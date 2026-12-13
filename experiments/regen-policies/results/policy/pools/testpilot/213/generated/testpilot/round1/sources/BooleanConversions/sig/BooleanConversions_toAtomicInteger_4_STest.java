package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Boolean true -> 1
        AtomicInteger fromTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull(fromTrue);
        assertEquals(1, fromTrue.get());

        // 2. Boolean false -> 0
        AtomicInteger fromFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull(fromFalse);
        assertEquals(0, fromFalse.get());

        // 3. Integer value -> same int value
        AtomicInteger fromInt = BooleanConversions.toAtomicInteger(Integer.valueOf(123), null);
        assertNotNull(fromInt);
        assertEquals(123, fromInt.get());

        // 4. Existing AtomicInteger should be returned unchanged (same reference)
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger fromAtomic = BooleanConversions.toAtomicInteger(original, null);
        assertSame("AtomicInteger instance should be returned unchanged", original, fromAtomic);

        // 5. Delegation to Converter for an unsupported type
        Object customObj = new Object();
        Converter mockConverter = mock(Converter.class);
        AtomicInteger expected = new AtomicInteger(99);
        when(mockConverter.convert(customObj, AtomicInteger.class)).thenReturn(expected);

        AtomicInteger fromCustom = BooleanConversions.toAtomicInteger(customObj, mockConverter);
        assertSame("Result should be the value returned by the mock converter", expected, fromCustom);
        verify(mockConverter, times(1)).convert(customObj, AtomicInteger.class);
    }
}
