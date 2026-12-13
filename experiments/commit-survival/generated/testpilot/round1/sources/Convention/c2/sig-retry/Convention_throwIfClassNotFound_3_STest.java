package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfClassNotFound_3_STest {

    @Test
    public void testThrowIfClassNotFound() {
        // 1. A known class should NOT cause an exception.
        try {
            Convention.throwIfClassNotFound("java.lang.String", this.getClass().getClassLoader());
        } catch (Throwable t) {
            fail("Expected no exception for an existing class, but got: " + t);
        }

        // 2. An unknown class should cause an IllegalArgumentException (the contract of Convention.throwIfClassNotFound).
        String bogusClassName = "com.cedarsoftware.util.DoesNotExist12345";
        try {
            Convention.throwIfClassNotFound(bogusClassName, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for a non‑existent class");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing class name.
            assertTrue("Exception message should contain the class name",
                    e.getMessage() != null && e.getMessage().contains(bogusClassName));
        } catch (Throwable t) {
            fail("Expected IllegalArgumentException, but got: " + t);
        }

        // 3. Passing a null ClassLoader is not supported by the current implementation.
        //    Use the thread's context ClassLoader explicitly to verify successful loading.
        try {
            Convention.throwIfClassNotFound("java.util.ArrayList", Thread.currentThread().getContextClassLoader());
        } catch (Throwable t) {
            fail("Expected no exception when using a valid ClassLoader for an existing class, but got: " + t);
        }
    }
}
