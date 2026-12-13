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

public class OffsetDateTimeConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a deterministic OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);

        // A mock Converter – the OffsetDateTime conversion does not depend on it,
        // but the method signature requires a non‑null argument.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – invoke the method under test
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(odt, mockConverter);

        // Assert – the result must be a non‑null AtomicLong with the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertThat("Result should be an instance of AtomicLong", result, instanceOf(AtomicLong.class));

        // Compute the expected value using the companion toLong method
        long expectedValue = OffsetDateTimeConversions.toLong(odt, mockConverter);
        assertEquals("AtomicLong value should match the value produced by toLong", expectedValue, result.get());

        // Additional sanity check: passing a plain Long should be converted unchanged
        Long plainLong = 123456789L;
        AtomicLong fromLong = OffsetDateTimeConversions.toAtomicLong(plainLong, mockConverter);
        assertEquals("AtomicLong from a Long should retain the same numeric value",
                plainLong.longValue(), fromLong.get());
    }
}
