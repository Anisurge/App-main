package to.kuudere.anisuge

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.memory.MemoryCache
import coil3.request.allowRgb565
import coil3.request.crossfade
import to.kuudere.anisuge.platform.androidAppContext

class MainActivity : ComponentActivity(), SingletonImageLoader.Factory {

    override fun newImageLoader(context: Context): ImageLoader {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val isLowMemory = activityManager.isLowRamDevice

        return ImageLoader.Builder(context).apply {
            allowRgb565(true)
            memoryCache(
                MemoryCache.Builder(context)
                    .maxSizePercent(if (isLowMemory) 0.02 else 0.05)
                    .build()
            )
            crossfade(300)
        }.build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidAppContext = applicationContext
        enableEdgeToEdge()
        setContent {
            App(onAppExit = { finishAffinity() })
        }
    }
}
