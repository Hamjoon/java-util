package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a known LocalDate and a mock Converter (not used for LocalDate conversion)
        LocalDate date = LocalDate.of(2020, 1, 1);
        long expectedEpochDay = date.toEpochDay(); // the long value LocalDateConversions should use
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        AtomicLong result = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert: the result is non‑null and contains the expected epoch‑day value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the epoch day of the LocalDate",
                     expectedEpochDay, result.get());

        // Additional sanity check using Hamcrest
        assertThat(result, is(notNullValue()));
        assertThat(result.get(), is((int) expectedEpochDay));
    }
}
