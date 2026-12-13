package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicBoolean(Object, Converter)}.
 */
public class YearConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – a mock Converter that returns a specific int for given inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("123"), Mockito.eq(Integer.class))).thenReturn(123);
        Mockito.when(mockConverter.convert(Mockito.eq("0"),   Mockito.eq(Integer.class))).thenReturn(0);
        Mockito.when(mockConverter.convert(Mockito.isNull(),   Mockito.eq(Integer.class))).thenReturn(0);

        // Act – non‑zero conversion should yield true
        AtomicBoolean resultTrue = YearConversions.toAtomicBoolean("123", mockConverter);
        // Act – zero conversion should yield false
        AtomicBoolean resultFalse = YearConversions.toAtomicBoolean("0", mockConverter);
        // Act – null conversion should also yield false
        AtomicBoolean resultNull = YearConversions.toAtomicBoolean(null, mockConverter);

        // Assert
        assertTrue("AtomicBoolean should be true when int conversion is non‑zero", resultTrue.get());
        assertFalse("AtomicBoolean should be false when int conversion is zero", resultFalse.get());
        assertFalse("AtomicBoolean should be false when input is null (treated as zero)", resultNull.get());
    }
}
