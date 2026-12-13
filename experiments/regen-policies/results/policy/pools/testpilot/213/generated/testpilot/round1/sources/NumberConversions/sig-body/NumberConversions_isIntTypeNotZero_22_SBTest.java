package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#isIntTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isIntTypeNotZero_22_SBTest {

    @Test
    public void testIsIntTypeNotZero() {
        // Arrange – a mock Converter that will return 0L on the first call and 42L on the second call
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(0L, 42L);   // sequential returns

        // Act & Assert – first call should be false because the converted long is 0
        boolean firstResult = NumberConversions.isIntTypeNotZero("anyObject", mockConverter);
        assertThat("Zero value should be reported as not‑int‑type‑not‑zero", firstResult, is(false));

        // Act & Assert – second call should be true because the converted long is non‑zero
        boolean secondResult = NumberConversions.isIntTypeNotZero("anyObject", mockConverter);
        assertThat("Non‑zero value should be reported as int‑type‑not‑zero", secondResult, is(true));

        // Verify that the converter was invoked exactly twice with the expected target type
        Mockito.verify(mockConverter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(Long.class));
    }
}
