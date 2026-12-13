package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_13_SDTest {

    /**
     * Verify that a known text resource can be loaded and that its content is non‑empty
     * and contains an expected fragment. The project’s root contains a {@code LICENSE.txt}
     * file which is packaged on the test class‑path; loading it should succeed.
     */
    @Test
    public void testLoadResourceAsString() {
        // Act: load the LICENSE.txt resource as a String
        String content = ClassUtilities.loadResourceAsString("LICENSE.txt");

        // Assert: the content should not be null and should contain a recognizable fragment
        assertNotNull("Resource content should not be null", content);
        assertThat("Resource content should contain the word 'Copyright'",
                content, Matchers.containsString("Copyright"));
        // Also ensure that the content is not just whitespace
        assertFalse("Resource content should not be empty or whitespace only",
                content.trim().isEmpty());
    }
}
