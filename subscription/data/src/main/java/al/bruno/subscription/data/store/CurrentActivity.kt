package al.bruno.subscription.data.store

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import org.koin.core.annotation.Single

/**
 * The activity in front of the user, as the store opens above it. Created with the app, to know the activity that is
 * already open when something is bought.
 *
 * @property value Null while the app is not in front, so nothing can open over another app.
 */
@Single(createdAtStart = true)
internal class CurrentActivity(context: Context) : Application.ActivityLifecycleCallbacks {

    var value: Activity? = null
        private set

    init {
        (context.applicationContext as Application).registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityResumed(activity: Activity) {
        value = activity
    }

    override fun onActivityPaused(activity: Activity) {
        if (value === activity) value = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
