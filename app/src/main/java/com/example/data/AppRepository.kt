package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val selfPackage: String = context.packageName

    // Compact LRU cache sized for smooth scrolling on low-RAM Android 10 devices (max ~12 MB)
    private val iconCache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(intent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val apps = resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackage }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val cls = info.activityInfo.name
                val label = runCatching { info.loadLabel(packageManager).toString() }
                    .getOrDefault(pkg)
                val appInfo = info.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                val pkgInfo = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L))
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.getPackageInfo(pkg, 0)
                    }
                }.getOrNull()

                val firstInstall = pkgInfo?.firstInstallTime ?: 0L
                val lastUpdate = pkgInfo?.lastUpdateTime ?: 0L
                val category = classifyApp(pkg, label, appInfo)

                InstalledApp(
                    packageName = pkg,
                    activityName = cls,
                    label = label.trim().ifEmpty { pkg },
                    category = category,
                    firstInstallTime = firstInstall,
                    lastUpdateTime = lastUpdate,
                    isSystemApp = isSystem
                )
            }
            .distinctBy { it.uniqueKey }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .toList()

        apps
    }

    suspend fun loadAppIcon(app: InstalledApp, sizePx: Int = 144): Bitmap? =
        withContext(Dispatchers.IO) {
            iconCache.get(app.uniqueKey)?.let { return@withContext it }
            val bitmap = runCatching {
                val component = android.content.ComponentName(app.packageName, app.activityName)
                val drawable = packageManager.getActivityIcon(component)
                drawableToBitmap(drawable, sizePx)
            }.recoverCatching {
                val drawable = packageManager.getApplicationIcon(app.packageName)
                drawableToBitmap(drawable, sizePx)
            }.getOrNull()

            if (bitmap != null) {
                iconCache.put(app.uniqueKey, bitmap)
            }
            bitmap
        }

    fun getCachedIcon(uniqueKey: String): Bitmap? = iconCache.get(uniqueKey)

    fun clearIconCache() {
        iconCache.evictAll()
    }

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = android.content.ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun launchCamera(): Boolean {
        return runCatching {
            val camIntent = Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(camIntent)
            true
        }.getOrElse {
            runCatching {
                val fallback = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun launchAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun classifyApp(
        pkg: String,
        label: String,
        appInfo: ApplicationInfo
    ): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.WORK_FINANCE
                ApplicationInfo.CATEGORY_GAME,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_AUDIO -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.TOOLS
            }
        }

        val combined = "$pkg $label".lowercase(Locale.getDefault())
        return when {
            containsAny(
                combined,
                "whatsapp", "instagram", "facebook", "telegram", "snapchat", "twitter",
                "messenger", "signal", "discord", "reddit", "linkedin", "messaging",
                "mms", "sms", "messages", "chat", "social", "threads", "contacts", "dialer", "phone"
            ) -> AppCategory.SOCIAL

            containsAny(
                combined,
                "youtube", "netflix", "spotify", "music", "video", "player", "vlc",
                "twitch", "tiktok", "hotstar", "prime", "disney", "game", "play games",
                "podcast", "mxplayer", "jiosaavn", "gaana", "radio"
            ) -> AppCategory.ENTERTAINMENT

            containsAny(
                combined,
                "camera", "gallery", "photo", "photos", "editor", "snapseed", "lightroom",
                "recorder", "scanner", "pix", "media"
            ) -> AppCategory.MEDIA

            containsAny(
                combined,
                "pay", "bank", "upi", "wallet", "finance", "gpay", "phonepe", "paytm",
                "docs", "sheets", "slides", "drive", "excel", "word", "pdf", "office",
                "mail", "gmail", "outlook", "calendar", "notes", "keep", "todo", "task",
                "notion", "slack", "teams", "zoom", "meet", "jio", "work"
            ) -> AppCategory.WORK_FINANCE

            containsAny(
                combined,
                "chrome", "browser", "firefox", "edge", "brave", "calculator", "calc",
                "clock", "alarm", "weather", "map", "maps", "compass", "file", "files",
                "manager", "search", "google", "translate", "store", "vending", "tool", "utility"
            ) -> AppCategory.TOOLS

            else -> AppCategory.OTHER
        }
    }

    private fun containsAny(text: String, vararg keys: String): Boolean =
        keys.any { text.contains(it) }

    private fun drawableToBitmap(drawable: Drawable, targetSize: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            return if (src.width > targetSize || src.height > targetSize) {
                Bitmap.createScaledBitmap(src, targetSize, targetSize, true)
            } else {
                src
            }
        }
        val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
