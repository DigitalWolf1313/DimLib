package qouteall.dimlib.config;

import eu.midnightdust.lib.config.MidnightConfig;

public class DimLibConfig extends MidnightConfig {
    // Marked client-only so MidnightLib does not generate a server command for it.
    @Client
    @Entry
    public static boolean suppressExperimentalWarning = false;
}
