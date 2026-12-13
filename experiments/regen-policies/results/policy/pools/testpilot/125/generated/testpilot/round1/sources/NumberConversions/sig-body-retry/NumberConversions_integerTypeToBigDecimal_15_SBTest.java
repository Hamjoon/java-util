package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#integerTypeToBigDecimal(Object, Converter)}.
 * The method expects an integer‑type value (or a {@link BigDecimal}/{@link BigInteger}) and
 * returns a {@link BigDecimal} representation of that value.  It does not attempt to
 * convert arbitrary non‑numeric objects, so the test verifies only the supported
 * numeric paths and ensures the supplied {@link Converter} is never invoked.
 */
public class NumberConversions_integerTypeToBigDecimal_15_SBTest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Arrange – a mock Converter that should never be called
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – verify conversion for each supported integer‑type
        assertThat(NumberConversions.integerTypeToBigDecimal(Long.valueOf(456L), mockConverter),
                   is(BigDecimal.valueOf(456L)));

        assertThat(NumberConversions.integerTypeToBigDecimal(Integer.valueOf(123), mockConverter),
                   is(BigDecimal.valueOf(123L)));

        assertThat(NumberConversions.integerTypeToBigDecimal(Short.valueOf((short) 7), mockConverter),
                   is(BigDecimal.valueOf(7L)));

        assertThat(NumberConversions.integerTypeToBigDecimal(Byte.valueOf((byte) 3), mockConverter),
                   is(BigDecimal.valueOf(3L)));

        assertThat(NumberConversions.integerTypeToBigDecimal(new BigInteger("999"), mockConverter),
                   is(new BigDecimal("999")));

        // When a BigDecimal is supplied it should be returned unchanged
        assertThat(NumberConversions.integerTypeToBigDecimal(new BigDecimal("123.45"), mockConverter),
                   is(new BigDecimal("123.45")));

        // Verify that the mock Converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
