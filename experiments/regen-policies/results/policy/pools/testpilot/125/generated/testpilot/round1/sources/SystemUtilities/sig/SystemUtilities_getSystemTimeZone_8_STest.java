package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.TimeZone;

public class SystemUtilities_getSystemTimeZone_8_STest {

    @Test
    public void testGetSystemTimeZone() {
        // Obtain the TimeZone via the utility method
        TimeZone tz = SystemUtilities.getSystemTimeZone();

        // The result should never be null
        assertNotNull("SystemUtilities.getSystemTimeZone() returned null", tz);

        // It should be the same as the JVM's default TimeZone
        TimeZone defaultTz = TimeZone.getDefault();
        assertEquals("Returned TimeZone ID does not match the default TimeZone ID",
                     defaultTz.getID(), tz.getID());

        // Verify the object is indeed a TimeZone instance (using Hamcrest for demonstration)
        assertThat(tz, Matchers.instanceOf(TimeZone.class));
    }
}
