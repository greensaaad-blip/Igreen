package app.igreen

import android.content.Context
import app.igreen.data.ContentRepository
import app.igreen.data.IgreenDb
import app.igreen.data.ProgressRepository
import app.igreen.speech.Listener
import app.igreen.speech.ModelStore
import app.igreen.speech.SherpaListener
import app.igreen.speech.SherpaSpeaker
import app.igreen.speech.Speaker

/** Single place that builds the app's long-lived objects. */
class AppContainer(context: Context) {
    val content = ContentRepository(context.assets)
    val progress = ProgressRepository(IgreenDb.get(context))
    val models = ModelStore(context)
    val speaker: Speaker = SherpaSpeaker(models)
    val listener: Listener = SherpaListener(context, models)
    val prefs = Prefs(context)
}
