package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toLong(Object, Converter)}.
 */
public class BooleanConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. Boolean values are converted directly to 1L (true) and 0L (false)
        // -----------------------------------------------------------------
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, null);
        assertThat(trueResult, is(1L));

        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, null);
        assertThat(falseResult, is(0L));

        // -----------------------------------------------------------------
        // 2. Non‑boolean values are delegated to the supplied Converter
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "12345";

        // Define the behaviour of the mock: when asked to convert the string
        // to a Long it should return the expected Long value.
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(12345L);

        Long delegatedResult = BooleanConversions.toLong(numericString, mockConverter);
        assertThat(delegatedResult, is(12345L));

        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(numericString, Long.class);
    }
}
