package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link BigDecimalConversions#toDate(Object, Converter)}.
 */
public class BigDecimalConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // Arrange: an Instant that we will ask the conversion routine to turn into a java.util.Date
        Instant instant = Instant.now();
        Date expected = Date.from(instant);

        // Act: invoke the static conversion method. The Converter argument is not used for
        // an Instant, so we can safely pass {@code null}.
        Date actual = BigDecimalConversions.toDate(instant, null);

        // Assert: the returned Date must be equal to the expected one.
        assertEquals("The Date produced from an Instant should match Date.from(instant)", expected, actual);
    }
}
