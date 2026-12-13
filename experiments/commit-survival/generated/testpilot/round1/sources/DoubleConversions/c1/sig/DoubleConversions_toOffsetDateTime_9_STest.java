package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;

/**
 * Tests for {@link DoubleConversions#toOffsetDateTime(Object, Converter)}.
 * This test verifies that when the source object is already an {@link OffsetDateTime},
 * the method returns the same instance without performing any conversion.
 */
public class DoubleConversions_toOffsetDateTime_9_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime now = OffsetDateTime.now();

        // Act: invoke the method under test with the OffsetDateTime instance
        OffsetDateTime result = DoubleConversions.toOffsetDateTime(now, null);

        // Assert: the returned value should be the exact same instance (identity)
        assertSame("The method should return the original OffsetDateTime instance when given one.", now, result);
    }
}
