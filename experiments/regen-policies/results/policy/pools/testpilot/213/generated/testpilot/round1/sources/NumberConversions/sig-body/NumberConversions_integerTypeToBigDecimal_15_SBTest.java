package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class NumberConversions_integerTypeToBigDecimal_15_SBTest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // 1. Direct integer value – no converter needed
        Integer intValue = 123;
        BigDecimal resultFromInt = NumberConversions.integerTypeToBigDecimal(intValue, null);
        assertEquals("BigDecimal from Integer should match its long value", BigDecimal.valueOf(123L), resultFromInt);

        // 2. Non‑numeric object – conversion delegated to Converter
        Object dummy = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a specific long when asked to convert the dummy object
        Mockito.when(mockConverter.convert(dummy, Long.class)).thenReturn(987L);

        BigDecimal resultFromDummy = NumberConversions.integerTypeToBigDecimal(dummy, mockConverter);
        assertEquals("BigDecimal from Converter should reflect the stubbed long value", BigDecimal.valueOf(987L), resultFromDummy);

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Long.class);
    }
}
