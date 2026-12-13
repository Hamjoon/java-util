package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests for {@link SystemUtilities#getSystemTimeZone()}.
 */
public class SystemUtilities_getSystemTimeZone_9_SUTest {

    @Test
    public void testGetSystemTimeZone() {
        // Arrange: obtain the JVM's default time zone directly.
        TimeZone expected = TimeZone.getDefault();

        // Act: call the method under test.
        TimeZone actual = SystemUtilities.getSystemTimeZone();

        // Assert: the method should never return null.
        assertNotNull("SystemUtilities.getSystemTimeZone() returned null", actual);

        // Assert: the returned TimeZone should be the same as the JVM default.
        // We compare the IDs because TimeZone implementations may return distinct objects
        // that represent the same zone.
        assertEquals("Returned TimeZone ID does not match the default", expected.getID(), actual.getID());

        // Optional: verify that the two references are the same instance (implementation‑specific).
        // This is a stronger guarantee but not required for correctness.
        // assertSame("Returned TimeZone instance differs from default", expected, actual);
    }
}
