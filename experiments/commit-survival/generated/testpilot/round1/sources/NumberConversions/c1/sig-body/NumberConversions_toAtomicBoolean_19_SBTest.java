package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link NumberConversions#toAtomicBoolean(Object, Converter)}.
 */
public class NumberConversions_toAtomicBoolean_19_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // direct numeric values
        assertThat(NumberConversions.toAtomicBoolean(0, null).get(), Matchers.is(false));
        assertThat(NumberConversions.toAtomicBoolean(5, null).get(), Matchers.is(true));
        assertThat(NumberConversions.toAtomicBoolean(0L, null).get(), Matchers.is(false));
        assertThat(NumberConversions.toAtomicBoolean(-3L, null).get(), Matchers.is(true));

        // String values that can be parsed as numbers
        assertThat(NumberConversions.toAtomicBoolean("0", null).get(), Matchers.is(false));
        assertThat(NumberConversions.toAtomicBoolean("123", null).get(), Matchers.is(true));

        // null input should be treated as zero → false
        assertThat(NumberConversions.toAtomicBoolean(null, null).get(), Matchers.is(false));

        // Using a mock Converter to control the long conversion result
        Converter mockConverter = Mockito.mock(Converter.class);
        Object custom = new Object();

        // Converter returns 0 → false
        Mockito.when(mockConverter.toLong(custom)).thenReturn(0L);
        assertThat(NumberConversions.toAtomicBoolean(custom, mockConverter).get(), Matchers.is(false));

        // Converter returns a non‑zero value → true
        Mockito.when(mockConverter.toLong(custom)).thenReturn(2L);
        assertThat(NumberConversions.toAtomicBoolean(custom, mockConverter).get(), Matchers.is(true));
    }
}
