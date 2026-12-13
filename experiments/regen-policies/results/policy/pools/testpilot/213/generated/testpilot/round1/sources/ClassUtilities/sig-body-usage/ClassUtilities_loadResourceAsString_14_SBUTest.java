package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link ClassUtilities#loadResourceAsString(String)}.
 * <p>
 * The test loads a well‑known text resource that is packaged with every Java
 * application – the JAR manifest file located at {@code META-INF/MANIFEST.MF}.
 * The manifest is guaranteed to be present on the classpath when the tests are
 * executed from a built JAR (or from the IDE’s class output directory).  The test
 * verifies that the method returns a non‑null, non‑empty string and that the
 * content includes the expected {@code Manifest-Version} header.
 */
public class ClassUtilities_loadResourceAsString_14_SBUTest {

    @Test
    public void testLoadResourceAsString() {
        // Act: load the manifest file as a UTF‑8 string
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");

        // Assert: the result must be a non‑null, non‑empty string
        assertNotNull("The manifest string should not be null", manifest);
        assertFalse("The manifest string should not be empty", manifest.isEmpty());

        // Assert: the manifest should contain the standard header
        assertThat("The manifest should contain the Manifest-Version header",
                manifest, Matchers.containsString("Manifest-Version"));
    }
}
