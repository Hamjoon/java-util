package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.time.Year;

import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test passed plain {@code Integer}, {@code String} and {@code Long}
 * values which caused a {@code ClassCastException} because {@code YearConversions}
 * expects a {@link java.time.Year} instance (or {@code null}).  This fixed version
 * supplies proper {@code Year} objects and verifies that the conversion result is
 * the expected {@link BigDecimal}.  It also confirms that the supplied
 * {@link Converter} is *not* invoked for valid {@code Year} inputs.
 */
public class YearConversions_toBigDecimal_10_SBTest {

    @Test
    public void testToBigDecimal() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter.  For valid Year inputs the conversion
        // logic does not delegate to the Converter, so we do not need to stub any
        // behaviour.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // Act – invoke the method under test with a variety of Year inputs.
        // --------------------------------------------------------------------
        BigDecimal fromYear2022 = YearConversions.toBigDecimal(Year.of(2022), mockConverter);
        BigDecimal fromYear1999 = YearConversions.toBigDecimal(Year.of(1999), mockConverter);
        BigDecimal fromNull     = YearConversions.toBigDecimal(null, mockConverter); // null → 0

        // --------------------------------------------------------------------
        // Assert – verify that the results match the expected BigDecimal values.
        // --------------------------------------------------------------------
        assertThat(fromYear2022, is(BigDecimal.valueOf(2022)));
        assertThat(fromYear1999, is(BigDecimal.valueOf(1999)));
        // When the source object is null, YearConversions#toInt returns 0,
        // therefore the BigDecimal result should be 0.
        assertThat(fromNull, is(BigDecimal.ZERO));

        // --------------------------------------------------------------------
        // Verify – ensure the mock Converter was never called because the
        // conversion logic handled the Year instances directly.
        // --------------------------------------------------------------------
        Mockito.verifyNoInteractions(mockConverter);
    }
}
