package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for the static {@code Converter.addConversion} method.
 */
public class Converter_addConversion_7_SBTest {

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1. Create two mock Convert implementations for String → Integer.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Convert<String, Integer> firstMock = (Convert<String, Integer>) Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<String, Integer> secondMock = (Convert<String, Integer>) Mockito.mock(Convert.class);

        // First mock simply parses the string.
        Mockito.when(firstMock.convert(Mockito.anyString(), Mockito.any()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Second mock returns the negative of the parsed integer (to distinguish it).
        Mockito.when(secondMock.convert(Mockito.anyString(), Mockito.any()))
               .thenAnswer(invocation -> -Integer.valueOf(invocation.getArgument(0)));

        // -----------------------------------------------------------------
        // 2. Register the first conversion – there is no previous conversion,
        //    so the method should return null.
        // -----------------------------------------------------------------
        Convert<?, ?> previous1 = Converter.addConversion(String.class, Integer.class, firstMock);
        assertThat("First registration should return null (no previous conversion)", previous1, is(nullValue()));

        // -----------------------------------------------------------------
        // 3. Register a second conversion for the same source/target pair.
        //    The method must return the previously registered conversion
        //    (i.e., the first mock).
        // -----------------------------------------------------------------
        Convert<?, ?> previous2 = Converter.addConversion(String.class, Integer.class, secondMock);
        assertThat("Second registration should return the first mock", previous2, sameInstance(firstMock));

        // -----------------------------------------------------------------
        // 4. Verify that the newly‑registered conversion is the one used by
        //    the Converter when converting a value.
        // -----------------------------------------------------------------
        Integer result = Converter.convert("123", Integer.class);
        assertThat("Result should be produced by the second conversion (negative value)", result, is(-123));

        // Ensure the second mock was actually invoked.
        Mockito.verify(secondMock, Mockito.times(1)).convert("123", Integer.class);
        // The first mock must not have been called for this conversion.
        Mockito.verify(firstMock, Mockito.never()).convert(Mockito.anyString(), Mockito.any());
    }
}
