package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

public class BooleanConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Mock converter that will be used for delegating conversion of unsupported types (e.g., String)
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong stubAtomic = new AtomicLong(123L);
        Mockito.when(mockConverter.convert("123", AtomicLong.class)).thenReturn(stubAtomic);

        // 1. Boolean true → AtomicLong(1)
        AtomicLong resultTrue = BooleanConversions.toAtomicLong(Boolean.TRUE, mockConverter);
        assertNotNull(resultTrue);
        assertEquals(1L, resultTrue.get());

        // 2. Boolean false → AtomicLong(0)
        AtomicLong resultFalse = BooleanConversions.toAtomicLong(Boolean.FALSE, mockConverter);
        assertNotNull(resultFalse);
        assertEquals(0L, resultFalse.get());

        // 3. Number (Integer) → AtomicLong with same long value
        AtomicLong resultNumber = BooleanConversions.toAtomicLong(Integer.valueOf(42), mockConverter);
        assertNotNull(resultNumber);
        assertEquals(42L, resultNumber.get());

        // 4. String that is not directly handled → delegated to Converter
        AtomicLong resultString = BooleanConversions.toAtomicLong("123", mockConverter);
        assertSame(stubAtomic, resultString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", AtomicLong.class);

        // 5. Null input should return null and never touch the converter
        Converter nullMock = Mockito.mock(Converter.class);
        AtomicLong resultNull = BooleanConversions.toAtomicLong(null, nullMock);
        assertNull(resultNull);
        Mockito.verifyNoInteractions(nullMock);
    }
}
