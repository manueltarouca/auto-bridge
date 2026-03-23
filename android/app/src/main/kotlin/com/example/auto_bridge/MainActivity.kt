package com.example.auto_bridge

import android.app.appfunctions.AppFunctionException
import android.app.appfunctions.AppFunctionManager
import android.app.appfunctions.ExecuteAppFunctionRequest
import android.app.appfunctions.ExecuteAppFunctionResponse
import android.app.appsearch.GenericDocument
import android.os.CancellationSignal
import android.os.OutcomeReceiver
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val channel = "com.example.auto_bridge/appfunctions"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channel).setMethodCallHandler { call, result ->
            when (call.method) {
                "executeFunction" -> {
                    val functionId = call.argument<String>("functionId") ?: run {
                        result.error("MISSING_ARG", "functionId is required", null)
                        return@setMethodCallHandler
                    }
                    val params = call.argument<Map<String, Any>>("params") ?: emptyMap()
                    executeAppFunction(functionId, params, result)
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun executeAppFunction(
        functionId: String,
        params: Map<String, Any>,
        result: MethodChannel.Result,
    ) {
        val manager = getSystemService(AppFunctionManager::class.java)

        // Build the inner param document with the actual values
        val innerDoc = GenericDocument.Builder<GenericDocument.Builder<*>>("", "", "param").apply {
            for ((key, value) in params) {
                when (value) {
                    is String -> setPropertyString(key, value)
                    is Boolean -> setPropertyBoolean(key, value)
                    is Int -> setPropertyLong(key, value.toLong())
                    is Long -> setPropertyLong(key, value)
                    is Double -> setPropertyDouble(key, value)
                    else -> setPropertyString(key, value.toString())
                }
            }
        }.build()

        // Wrap in the outer parameters document with "param" as the key
        // matching the function signature: fun xyz(context, param: Params)
        val paramsDoc = if (params.isNotEmpty()) {
            GenericDocument.Builder<GenericDocument.Builder<*>>("", "", "parameters")
                .setPropertyDocument("param", innerDoc)
                .build()
        } else {
            GenericDocument.Builder<GenericDocument.Builder<*>>("", "", "parameters").build()
        }

        val request = ExecuteAppFunctionRequest.Builder(packageName, functionId)
            .setParameters(paramsDoc)
            .build()

        manager.executeAppFunction(
            request,
            mainExecutor,
            CancellationSignal(),
            object : OutcomeReceiver<ExecuteAppFunctionResponse, AppFunctionException> {
                override fun onResult(response: ExecuteAppFunctionResponse) {
                    val resultDoc = response.resultDocument
                    result.success(genericDocumentToMap(resultDoc))
                }

                override fun onError(error: AppFunctionException) {
                    result.error(
                        "EXEC_ERROR",
                        "Code ${error.errorCode}: ${error.errorMessage}",
                        null,
                    )
                }
            }
        )
    }

    private fun genericDocumentToMap(doc: GenericDocument): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        for (name in doc.propertyNames) {
            val stringValues = doc.getPropertyStringArray(name)
            val longValues = doc.getPropertyLongArray(name)
            val doubleValues = doc.getPropertyDoubleArray(name)
            val boolValues = doc.getPropertyBooleanArray(name)
            val docValues = doc.getPropertyDocumentArray(name)

            when {
                stringValues != null && stringValues.isNotEmpty() ->
                    map[name] = if (stringValues.size == 1) stringValues[0] else stringValues.toList()
                longValues != null && longValues.isNotEmpty() ->
                    map[name] = if (longValues.size == 1) longValues[0] else longValues.toList()
                doubleValues != null && doubleValues.isNotEmpty() ->
                    map[name] = if (doubleValues.size == 1) doubleValues[0] else doubleValues.toList()
                boolValues != null && boolValues.isNotEmpty() ->
                    map[name] = if (boolValues.size == 1) boolValues[0] else boolValues.toList()
                docValues != null && docValues.isNotEmpty() ->
                    map[name] = docValues.map { genericDocumentToMap(it) }
            }
        }
        return map
    }
}
