package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class NumberConversions_toAtomicLong_17_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct numeric conversion without a Converter
        AtomicLong fromLong = NumberConversions.toAtomicLong(456L, null);
        assertNotNull("Result should not be null", fromLong);
        assertEquals("AtomicLong should contain the original long value", 456L, fromLong.get());

        // 2. Conversion of a String using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Expect the converter to be asked to convert the String "123" to a Long
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);

        AtomicLong fromString = NumberConversions.toAtomicLong("123", mockConverter);
        assertNotNull("Result should not be null when using a Converter", fromString);
        assertEquals("AtomicLong should contain the value supplied by the Converter", 123L, fromString.get());

        // Verify that the mock was actually invoked as expected
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", Long.class);
    }
}
