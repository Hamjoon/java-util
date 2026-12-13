package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_loadResourceAsString_14_SBDTest {

    @Test
    public void testLoadResourceAsString() {
        // Load a well‑known text resource that is always present in a JAR.
        String content = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The loaded content should not be null", content);
        // The manifest file always contains the Manifest-Version header.
        assertThat("The manifest should contain the Manifest-Version header",
                content, Matchers.containsString("Manifest-Version"));
    }
}
