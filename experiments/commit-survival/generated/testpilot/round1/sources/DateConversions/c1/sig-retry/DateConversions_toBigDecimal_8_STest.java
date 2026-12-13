package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test passed a {@link String} which caused a {@code ClassCastException}
 * because {@code DateConversions.toBigDecimal} expects a {@link Date} (or a value that
 * can be interpreted as a date) and casts the argument to {@code Date} without an
 * {@code instanceof} check.  This fixed test supplies a real {@code Date} instance,
 * computes the expected {@code BigDecimal} from the date's epoch milliseconds and
 * verifies that the conversion is performed correctly.  It also confirms that the
 * supplied {@link Converter} is *not* used for a {@code Date} value.
 */
public class DateConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal_WithDate() {
        // Arrange: a concrete Date instance and a mock Converter (which should stay unused)
        Date date = new Date(123_456_789L);               // epoch milliseconds
        BigDecimal expected = new BigDecimal(date.getTime());

        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static method under test
        BigDecimal actual = DateConversions.toBigDecimal(date, mockConverter);

        // Assert: the conversion result must equal the expected BigDecimal
        assertThat("Conversion of a Date should yield its epoch milliseconds as BigDecimal",
                   actual, is(expected));

        // Verify that the mock Converter was never called – Date values are handled directly
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
