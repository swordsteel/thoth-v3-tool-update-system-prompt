package ltd.lulz.thoth.tool

import ltd.lulz.thoth.library.event.Event
import ltd.lulz.thoth.library.event.ThothLogger
import ltd.lulz.thoth.library.event.model.PromptEvent
import ltd.lulz.thoth.library.plugin.PluginType
import ltd.lulz.thoth.library.plugin.util.REGEX_WHITESPACE
import ltd.lulz.thoth.library.tool.ToolProvider
import ltd.lulz.thoth.library.tool.model.ThothTool
import ltd.lulz.thoth.library.tool.model.ThothToolProperty
import ltd.lulz.thoth.library.tool.model.ThothToolResponse
import ltd.lulz.thoth.library.tool.model.ThothToolType

private val logger = ThothLogger.logger("ToolUpdateSystemPrompt")

class UpdateSystemPrompt : ToolProvider {

    override val type: PluginType = PluginType.TOOL_PROVIDER

    override val id = "update-system-prompt"

    override val toolType: ThothToolType = ThothToolType.CORE

    override val name: String = "update_system_prompt"

    override val description: String = "Modifies the current task or next turn instructions." +
        " This core tool applies changes without triggering a new loop." +
        " Changes take effect from the next iteration onward"

    override fun getDetails(): String = """
        This is a CORE tool that modifies the system prompt for future turns.
        
        When to use it:
        • The user's request changes the overall goal or project
        • You finished one phase and want to start a new one
        • You need to give yourself specific strategy or constraints for the next response
        • After using several tools and the context has shifted
        • The conversation has drifted and you want to refocus
        
        Guidelines for good parameters:
        
        current_task:
        - Should be 1-2 clear sentences describing the current high-level goal
        - Example: "Helping the user build a persistent memory system for the Thoth agent"
        - Example: "Debugging and improving the conversation flow and tool usage logic"
        
        next_instructions:
        - Short, actionable instructions for the immediate next turn
        - Can be multiple sentences if needed
        - Use 'continue normally' only when no meaningful change is required
        - Good example: "Focus on implementing the shouldContinue flag in tool responses and updating the main agent loop accordingly."
        - Bad example: "Keep going" or "Be helpful"
        
        Important:
        - This tool does NOT trigger another loop
        - Changes take effect from the next iteration onward
        - Be precise and strategic when calling this tool
    """.trimIndent()

    override fun getSchema(): ThothTool = ThothTool(
        name = name,
        description = description,
        parameters = listOf(
            ThothToolProperty(
                required = true,
                name = "current_task",
                description = "Clear description of what you are currently working on (1-2 sentences).",
            ),
            ThothToolProperty(
                required = true,
                name = "next_instructions",
                description = "Instructions for the next turn. Use 'continue normally' if no change needed.",
            ),
        ),
    )

    override suspend fun initialize(config: String?) {

        val rule: String = """
            |IMPORTANT RULES:
            |- Use `update_system_prompt` to guide your NEXT iteration forward.
            |- Call it if:
            |   • You want to change or clarify the **CURRENT TASK**
            |   • You need to give yourself **NEXT INSTRUCTIONS** for what to do next
            |- If you only answered the user normally, do NOT call update_system_prompt.
        """.trimMargin()
        Event.prompt.tryEmit(
            PromptEvent.Rule(name = "update-system-prompt", data = rule),
        )

    }

    override suspend fun execute(
        args: Map<String, String>,
    ): ThothToolResponse {
        logger.trace { "Executing $name with args: $args" }

        args["current_task"]?.takeIf { it.isNotBlank() }?.let {
            val update = PromptEvent.Instruction(
                name = "current-task",
                data = """
                    CURRENT TASK:
                    ${it.replace(REGEX_WHITESPACE, " ")}
                """.trimIndent(),
            )
            Event.prompt.tryEmit(update)
        }

        args["next_instructions"]?.takeIf { it.isNotBlank() }?.let {
            val update = PromptEvent.Instruction(
                name = "next-instructions",
                data = """
                    NEXT INSTRUCTIONS:
                    ${it.replace(REGEX_WHITESPACE, " ")}
                """.trimIndent(),
            )
            Event.prompt.tryEmit(update)
        }

        return ThothToolResponse("System prompt updated successfully.")
    }
}
