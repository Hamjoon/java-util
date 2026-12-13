package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SDTest {

    @Test
    public void testGetClassLoader() {
        // -----------------------------------------------------------------
        // 1. A class that is loaded by a concrete (non‑bootstrap) class loader.
        //    The utility should simply return that class's own loader.
        // -----------------------------------------------------------------
        ClassLoader expectedForUtility = ClassUtilities.class.getClassLoader();
        ClassLoader actualForUtility   = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull("ClassUtilities' loader must not be null", actualForUtility);
        assertSame("Utility should return the class's own loader", expectedForUtility, actualForUtility);

        // -----------------------------------------------------------------
        // 2. A bootstrap class (e.g., java.lang.String) whose getClassLoader()
        //    returns null. The utility must fall back to a usable loader –
        //    typically the thread‑context loader, or the system loader if the
        //    former is unavailable.
        // -----------------------------------------------------------------
        ClassLoader fallback = Thread.currentThread().getContextClassLoader();
        if (fallback == null) {
            fallback = ClassLoader.getSystemClassLoader();
        }

        ClassLoader actualForString = ClassUtilities.getClassLoader(String.class);
        assertNotNull("Fallback loader must not be null for bootstrap classes", actualForString);
        assertSame("Utility should fall back to the thread‑context (or system) loader", fallback, actualForString);
    }
}
