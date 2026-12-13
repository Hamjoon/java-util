package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SystemUtilities_getAvailableProcessors_2_SBUTest {

    @Test
    public void testGetAvailableProcessors() {
        int expected = Math.max(1, Runtime.getRuntime().availableProcessors());
        int actual = SystemUtilities.getAvailableProcessors();
        assertEquals("The number of available processors should match the runtime value (minimum 1).",
                     expected, actual);
    }
}
