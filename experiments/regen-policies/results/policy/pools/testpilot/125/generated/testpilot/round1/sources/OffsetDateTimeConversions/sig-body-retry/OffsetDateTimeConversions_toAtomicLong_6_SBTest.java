package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.mock;

/**
 * Fixed test for {@link OffsetDateTimeConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@code Long} value to the method,
 * which caused a {@code ClassCastException} because the implementation
 * expects an {@code OffsetDateTime} (or a type that can be converted to it).
 * The test now only supplies valid inputs and verifies the expected behaviour.
 */
public class OffsetDateTimeConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a deterministic OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);

        // A mock Converter – the OffsetDateTime conversion does not depend on it,
        // but the method signature requires a non‑null argument.
        Converter mockConverter = mock(Converter.class);

        // Act – invoke the method under test
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(odt, mockConverter);

        // Assert – the result must be a non‑null AtomicLong with the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertThat("Result should be an instance of AtomicLong", result, instanceOf(AtomicLong.class));

        // Compute the expected value using the companion toLong method
        long expectedValue = OffsetDateTimeConversions.toLong(odt, mockConverter);
        assertEquals("AtomicLong value should match the value produced by toLong",
                     expectedValue, result.get());
    }
}
