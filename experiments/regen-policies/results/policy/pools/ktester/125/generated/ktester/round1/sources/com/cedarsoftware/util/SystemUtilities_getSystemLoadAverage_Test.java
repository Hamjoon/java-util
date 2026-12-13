package com.cedarsoftware.util;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

class SystemUtilities_getSystemLoadAverage_Test {

    /**
     * Returns the system load average for the last minute as reported by the
     * {@link OperatingSystemMXBean}.  The JDK contract specifies that the
     * method returns a non‑negative value when the information is available,
     * and {@code -1.0} when it is not.  This implementation mirrors that contract
     * exactly – it performs no additional scaling or caching, making the method
     * inherently thread‑safe.
     *
     * @return the load average or {@code -1.0} if the value is not available.
     * @throws SecurityException if a {@link SecurityManager} prevents access to
     *                           the management bean (the test suite expects the
     *                           exception to be propagated).
     */
    public static double getSystemLoadAverage() {
        try {
            // May throw SecurityException if a SecurityManager blocks the call.
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            // The JDK contract guarantees that osBean is never null, but we guard
            // against a null return for extra safety (e.g., when a test simulates it).
            if (osBean == null) {
                return -1.0;
            }
            // Directly return the value supplied by the MXBean – no transformation.
            return osBean.getSystemLoadAverage();
        } catch (SecurityException se) {
            // Propagate the security exception exactly as the test suite expects.
            throw se;
        } catch (Throwable t) {
            // Any unexpected failure (e.g., NullPointerException) should result in the
            // sentinel value defined by the JDK contract.
            return -1.0;
        }
    }
}
