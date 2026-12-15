package dev.kosmio.hikari.changelist

import com.intellij.mcpserver.McpToolFilterProvider
import com.intellij.mcpserver.McpToolFilterProvider.McpToolFilterContext
import com.intellij.mcpserver.McpToolInvocationMode
import com.intellij.mcpserver.impl.McpServerService
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Switches off the MCP server's own changelist tools (`ChangeListToolset`, bundled from 2026.3), so that
 * [HikariChangelistToolset] is the only changelist surface a client sees.
 *
 * The server keeps one tool per name, and two of the bundled tools share a name with this plugin's:
 * `create_changelist` and `delete_changelist`. Which of a pair survives follows registration order, and the
 * bundled one takes neither `files` nor `from`. The rest of the bundled set moves whole files with no
 * `from`, so it can take another session's hunks along, and has no route for unversioned files.
 *
 * Matched by toolset class, never by tool name, because the names it shares are exactly the ones to keep.
 * Registered `order="last"`: providers run in extension order, and the IDE's own Exposed Tools provider
 * re-enables every tool the user has not switched off, so an earlier filter would be undone. On 2026.2,
 * which has no bundled changelist tools, it matches nothing.
 */
class BuiltInChangelistToolsFilter : McpToolFilterProvider {

    override fun applyFilters(
        context: McpToolFilterContext,
        clientInfo: Implementation?,
        sessionOptions: McpServerService.McpSessionOptions?,
        invocationMode: McpToolInvocationMode,
    ) {
        context.updateState(false, null) { it.descriptor.category.fullyQualifiedName == BUILT_IN_TOOLSET }
    }

    /** The filter depends on nothing that changes, so it never asks for the tool list to be recomputed. */
    override fun getUpdates(
        clientInfo: Implementation?,
        scope: CoroutineScope,
        sessionOptions: McpServerService.McpSessionOptions?,
        invocationMode: McpToolInvocationMode,
    ): Flow<Unit> = emptyFlow()

    private companion object {
        const val BUILT_IN_TOOLSET = "com.intellij.mcpserver.toolsets.vcs.ChangeListToolset"
    }
}
