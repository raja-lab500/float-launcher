package com.arpit.floatlauncher.system

import java.lang.reflect.Method

/**
 * Lets this app call a few hidden framework methods (used for freeform windows).
 * Pure Kotlin, no library. It runs once, and only when a freeform launch is asked for.
 * It never throws: on failure the caller falls back to a normal launch.
 */
object HiddenApi {
    @Volatile private var attempted = false
    @Volatile private var granted = false

    @Synchronized
    fun ensureExempt(): Boolean {
        if (attempted) return granted
        attempted = true
        granted = try {
            val classClass: Class<*> = Class::class.java
            val classArrayType: Class<*> = arrayOf<Class<*>>()::class.java
            val stringArrayType: Class<*> = arrayOf<String>()::class.java
            val forName = classClass.getDeclaredMethod("forName", String::class.java)
            val getDeclaredMethod = classClass.getDeclaredMethod(
                "getDeclaredMethod",
                String::class.java,
                classArrayType,
            )
            val vmRuntimeClass = forName.invoke(null, "dalvik.system.VMRuntime") as Class<*>
            val getRuntime = getDeclaredMethod.invoke(vmRuntimeClass, "getRuntime", arrayOf<Class<*>>()) as Method
            val setExemptions = getDeclaredMethod.invoke(
                vmRuntimeClass,
                "setHiddenApiExemptions",
                arrayOf<Class<*>>(stringArrayType),
            ) as Method
            val runtime = getRuntime.invoke(null)
            setExemptions.invoke(runtime, arrayOf("L"))
            true
        } catch (t: Throwable) {
            false
        }
        return granted
    }
}
