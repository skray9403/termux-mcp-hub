package com.skray9403.mcphub.model

import org.junit.Assert.assertEquals
import org.junit.Test

class HubEventParserTest {
    @Test
    fun parsesAllBroadcastKindsCleanly() {
        assertEquals(EventKind.MCP_STATUS, HubEventParser.parseKind("mcp_status"))
        assertEquals(EventKind.CONTROL, HubEventParser.parseKind("control_start"))
        assertEquals(EventKind.JOB, HubEventParser.parseKind("job_done"))
        assertEquals(EventKind.CI, HubEventParser.parseKind("ci_status"))
        assertEquals(EventKind.INFO, HubEventParser.parseKind(null))
    }
}
