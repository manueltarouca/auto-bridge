package com.example.auto_bridge

import androidx.appfunctions.AppFunctionContext
import androidx.appfunctions.AppFunctionSchemaDefinition
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.service.AppFunction

// ── Schema definitions ──────────────────────────────────────────────────────

@AppFunctionSchemaDefinition(name = "getJiraTicketStatus", version = 1, category = "productivity")
interface GetJiraTicketStatus {
    @AppFunctionSerializable(isDescribedByKDoc = true)
    /** Parameters for looking up a Jira ticket. */
    data class Params(
        /** The Jira ticket key, for example PROJ-123. */
        val ticketKey: String,
    )

    @AppFunctionSerializable(isDescribedByKDoc = true)
    /** A Jira ticket with its key, summary, status, and assignee. */
    data class Result(
        val key: String,
        val summary: String,
        val status: String,
        val assignee: String,
    )

    fun getJiraTicketStatus(appFunctionContext: AppFunctionContext, param: Params): Result
}

@AppFunctionSchemaDefinition(name = "getMyJiraTickets", version = 1, category = "productivity")
interface GetMyJiraTickets {
    @AppFunctionSerializable(isDescribedByKDoc = true)
    /** A Jira ticket with its key, summary, status, and assignee. */
    data class JiraTicket(
        val key: String,
        val summary: String,
        val status: String,
        val assignee: String,
    )

    @AppFunctionSerializable(isDescribedByKDoc = true)
    /** The list of Jira tickets assigned to the current user. */
    data class Result(
        val tickets: List<JiraTicket>,
    )

    fun getMyJiraTickets(appFunctionContext: AppFunctionContext): Result
}

@AppFunctionSchemaDefinition(name = "toggleSmartHomeDevice", version = 1, category = "home")
interface ToggleSmartHomeDevice {
    @AppFunctionSerializable(isDescribedByKDoc = true)
    /** Parameters for toggling a smart home device. */
    data class Params(
        /** The name of the smart home device, such as living room lights or garage door. */
        val deviceName: String,
        /** True to turn the device on, false to turn it off. */
        val turnOn: Boolean,
    )

    @AppFunctionSerializable(isDescribedByKDoc = true)
    /** The result of toggling a smart home device, including device name and new state. */
    data class Result(
        val deviceName: String,
        val newState: String,
        val message: String,
    )

    fun toggleSmartHomeDevice(appFunctionContext: AppFunctionContext, param: Params): Result
}

// ── Implementations ─────────────────────────────────────────────────────────

class GetJiraTicketStatusImpl : GetJiraTicketStatus {
    /**
     * Get the status of a Jira ticket by its key, such as PROJ-123.
     *
     * @param appFunctionContext The context for this function execution.
     * @param param The ticket lookup parameters.
     */
    @AppFunction(isDescribedByKDoc = true)
    override fun getJiraTicketStatus(
        appFunctionContext: AppFunctionContext,
        param: GetJiraTicketStatus.Params,
    ): GetJiraTicketStatus.Result {
        return GetJiraTicketStatus.Result(
            key = param.ticketKey,
            summary = "Implement login screen redesign",
            status = "In Progress",
            assignee = "Manuel Martins",
        )
    }
}

class GetMyJiraTicketsImpl : GetMyJiraTickets {
    /**
     * Get a list of Jira tickets currently assigned to me.
     *
     * @param appFunctionContext The context for this function execution.
     */
    @AppFunction(isDescribedByKDoc = true)
    override fun getMyJiraTickets(
        appFunctionContext: AppFunctionContext,
    ): GetMyJiraTickets.Result {
        return GetMyJiraTickets.Result(
            tickets = listOf(
                GetMyJiraTickets.JiraTicket("AB-1", "Set up AppFunctions for Gemini", "Done", "Manuel Martins"),
                GetMyJiraTickets.JiraTicket("AB-2", "Implement Jira OAuth flow", "In Progress", "Manuel Martins"),
                GetMyJiraTickets.JiraTicket("AB-3", "Add Home Assistant integration", "To Do", "Manuel Martins"),
            )
        )
    }
}

class ToggleSmartHomeDeviceImpl : ToggleSmartHomeDevice {
    /**
     * Toggle a smart home device on or off using Home Assistant. For example, turn on the living room lights.
     *
     * @param appFunctionContext The context for this function execution.
     * @param param The device toggle parameters.
     */
    @AppFunction(isDescribedByKDoc = true)
    override fun toggleSmartHomeDevice(
        appFunctionContext: AppFunctionContext,
        param: ToggleSmartHomeDevice.Params,
    ): ToggleSmartHomeDevice.Result {
        val state = if (param.turnOn) "on" else "off"
        return ToggleSmartHomeDevice.Result(
            deviceName = param.deviceName,
            newState = state,
            message = "Successfully turned $state the ${param.deviceName}",
        )
    }
}
