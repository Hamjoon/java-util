package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import java.time.Year;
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
        // Arrange – create a mock Converter that will return a non‑zero int first,
        // then zero on the second call.
        Converter mockConverter = Mockito.mock(Converter.class);
        // First call – return 7 (non‑zero)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenReturn(7);

        // Act – convert a Year that should become true
        AtomicBoolean trueResult = YearConversions.toAtomicBoolean(Year.of(2020), mockConverter);
        // Assert – the AtomicBoolean should be true
        assertTrue("AtomicBoolean should be true when underlying int is non‑zero", trueResult.get());

        // Re‑program the mock to return 0 for the next conversion
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenReturn(0);

        // Act – convert a Year that should become false
        AtomicBoolean falseResult = YearConversions.toAtomicBoolean(Year.of(2021), mockConverter);
        // Assert – the AtomicBoolean should be false
        assertFalse("AtomicBoolean should be false when underlying int is zero", falseResult.get());

        // Verify that the converter was invoked at least twice with the expected target type
        Mockito.verify(mockConverter, Mockito.atLeast(2))
               .convert(Mockito.any(), Mockito.eq(Integer.class));
    }
}
