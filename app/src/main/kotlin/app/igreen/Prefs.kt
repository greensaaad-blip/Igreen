package app.igreen

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Small settings kept in SharedPreferences. speed 0 means "follow the placement tier". */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("igreen", Context.MODE_PRIVATE)

    private val _speed = MutableStateFlow(sp.getFloat("speed", 0f))
    val speed: StateFlow<Float> = _speed
    fun setSpeed(v: Float) { sp.edit().putFloat("speed", v).apply(); _speed.value = v }

    private val _skippedSetup = MutableStateFlow(sp.getBoolean("skippedSetup", false))
    val skippedSetup: StateFlow<Boolean> = _skippedSetup
    fun setSkippedSetup(v: Boolean) { sp.edit().putBoolean("skippedSetup", v).apply(); _skippedSetup.value = v }
}
