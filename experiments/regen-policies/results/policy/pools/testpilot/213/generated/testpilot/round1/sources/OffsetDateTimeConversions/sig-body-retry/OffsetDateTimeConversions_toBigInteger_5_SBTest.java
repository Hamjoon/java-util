package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code OffsetDateTimeConversions.toBigInteger(Object, Converter)} method.
 * The test verifies that the method correctly delegates to {@code InstantConversions.toBigInteger}
 * after converting the supplied {@code OffsetDateTime} to an {@code Instant}.
 */
public class OffsetDateTimeConversions_toBigInteger_5_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – create a mock Converter (the conversion logic does not depend on it for this test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal case – an OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.now();               // any non‑null value works
        Instant instant = odt.toInstant();                       // the expected intermediate result

        // Compute the expected BigInteger using the same Instant conversion utility
        BigInteger expected = InstantConversions.toBigInteger(instant, mockConverter);

        // Act – invoke the method under test
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, mockConverter);

        // Assert – the result must match the expected value
        assertThat("BigInteger conversion of OffsetDateTime should match Instant conversion",
                actual, is(equalTo(expected)));
    }

    @Test
    public void testToBigInteger_NullInput() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – a null OffsetDateTime should cause a NullPointerException
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toBigInteger(null, mockConverter));
    }
}
