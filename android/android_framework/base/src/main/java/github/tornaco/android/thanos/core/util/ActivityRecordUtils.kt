package github.tornaco.android.thanos.core.util

import android.content.Intent
import android.os.IBinder
import android.view.Display
import com.elvishew.xlog.XLog
import github.tornaco.android.thanos.core.os.Classes.activityRecordClass
import util.XposedHelpers
import util.XposedHelpersExt


object ActivityRecordUtils {
    // final ActivityRecord r = ActivityRecord.forTokenLocked(token);
    fun forTokenLocked(token: IBinder?, classLoader: ClassLoader): Any? {
        return if (token == null) null else try {
            val clazz = classLoader.activityRecordClass()
            XposedHelpers.callStaticMethod(
                clazz,
                "forTokenLocked",
                token
            )
        } catch (e: Throwable) {
            XLog.e(e, "ActivityRecordUtils#forTokenLocked error")
            null
        }
    }

    fun getIntent(activityRecord: Any?): Intent? {
        return if (activityRecord == null) {
            null
        } else try {
            XposedHelpers.getObjectField(activityRecord, "intent") as Intent
        } catch (e: Throwable) {
            XLog.e(e, "ActivityRecordUtils#getIntent error")
            null
        }
    }

    fun getUid(activityRecord: Any?): Int {
        if (activityRecord == null) return -1

        // Prefer getUid() for AOSP and OneUI 8 and below, where ActivityRecord exposes it.
        val byMethod = kotlin.runCatching {
            XposedHelpers.callMethod(activityRecord, "getUid") as Int
        }.getOrNull()
        if (byMethod != null) return byMethod

        // Android 17 / OneUI 9 removed getUid(); ActivityRecord exposes a public uid field instead.
        val byField = kotlin.runCatching {
            XposedHelpersExt.getIntFieldWithPotentialNames(activityRecord, "uid", "mUid")
        }.getOrNull()
        if (byField != null) return byField

        // Last resort: mirror what getUid() did internally -> info.applicationInfo.uid / info.uid.
        val byInfo = kotlin.runCatching {
            val info = XposedHelpers.getObjectField(activityRecord, "info")
            kotlin.runCatching {
                val appInfo = XposedHelpers.getObjectField(info, "applicationInfo")
                XposedHelpersExt.getIntFieldWithPotentialNames(appInfo, "uid")
            }.getOrNull() ?: XposedHelpersExt.getIntFieldWithPotentialNames(info, "uid")
        }.getOrNull()
        if (byInfo != null) return byInfo

        XLog.e("ActivityRecordUtils#getUid error: no accessor worked for ${activityRecord.javaClass.name}")
        return -1
    }

    fun getDisplayId(activityRecord: Any?): Int {
        if (activityRecord == null) return Display.INVALID_DISPLAY

        // Prefer getDisplayId() for AOSP and OneUI 8 and below.
        val byMethod = kotlin.runCatching {
            XposedHelpers.callMethod(activityRecord, "getDisplayId") as Int
        }.getOrNull()
        if (byMethod != null) return byMethod

        // Android 17 / OneUI 9 may remove getDisplayId(); fall back to public/private fields.
        val byField = kotlin.runCatching {
            XposedHelpersExt.getIntFieldWithPotentialNames(activityRecord, "displayId", "mDisplayId")
        }.getOrNull()
        if (byField != null) return byField

        // Last resort: the owning Task usually carries the same display id.
        val byTask = kotlin.runCatching {
            val task = getTaskRecord(activityRecord)
            XposedHelpersExt.getIntFieldWithPotentialNames(task, "mDisplayId", "displayId")
        }.getOrNull()
        if (byTask != null) return byTask

        XLog.e("ActivityRecordUtils#getDisplayId error: no accessor worked for ${activityRecord.javaClass.name}")
        return Display.INVALID_DISPLAY
    }


    // This method is useless, can not be used as check if Activity is shown.
    fun isVisible(activityRecord: Any?): Boolean {
        return if (OsUtils.isROrAbove()) {
            isVisibleAndroid11Plus(activityRecord)
        } else {
            nowVisibleAndroid10(activityRecord)
        }
    }

    // Since Android11
    private fun isVisibleAndroid11Plus(activityRecord: Any?): Boolean {
        return if (activityRecord == null) {
            false
        } else try {
            XposedHelpers.callMethod(activityRecord, "isVisible") as Boolean
        } catch (e: Throwable) {
            XLog.e(e, "ActivityRecordUtils#isVisible error")
            false
        }
    }

    // Android 10
    private fun nowVisibleAndroid10(activityRecord: Any?): Boolean {
        return if (activityRecord == null) {
            false
        } else try {
            XposedHelpers.getBooleanField(activityRecord, "nowVisible")
        } catch (e: Throwable) {
            XLog.e(e, "ActivityRecordUtils#nowVisible error")
            false
        }
    }

    fun getTaskRecord(activityRecord: Any?): Any? {
        if (activityRecord == null) return null
        return kotlin.runCatching {
            XposedHelpers.getObjectField(activityRecord, "task").also {
                XLog.d("getTaskRecord .task: $it")
            }
        }.getOrElse {
            kotlin.runCatching {
                XLog.e(it, "getTaskRecord err, fallback to use #getTask.")
                XposedHelpers.callMethod(activityRecord, "getTask")
            }.getOrElse {
                XLog.e(it, "getTaskRecord err, fallback to use #getTaskRecord.")
                XposedHelpers.callMethod(activityRecord, "getTaskRecord")
            }
        }
    }

    fun getTaskId(activityRecord: Any?): Int {
        if (activityRecord == null) return -1
        val task = getTaskRecord(activityRecord)
        return XposedHelpersExt.getIntFieldWithPotentialNames(task, "mTaskId", "taskId")
    }
}