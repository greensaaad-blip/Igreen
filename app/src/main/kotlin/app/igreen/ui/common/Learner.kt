package app.igreen.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.igreen.core.placement.Tier

data class Learner(val tier: Tier, val speed: Float, val skipBasics: Boolean)

@Composable
fun learner(): Learner {
    val c = container()
    val placement by c.progress.placement().collectAsState(initial = null)
    val override by c.prefs.speed.collectAsState()
    val tier = placement?.tier ?: Tier.SUPPORTED
    return Learner(tier, if (override > 0f) override else tier.speed, placement?.skipBasics ?: false)
}

/** Titles of all eight situations; only those with content files open in this phase. */
val LevelTitles = listOf(
    "الأساسيات: التعارف والأرقام",
    "الاستفسار عن المنتج",
    "الوثائق والجودة",
    "السعر والكميات",
    "التفاوض والاتفاق",
    "الشحن والدفع",
    "المشاكل والشكاوى",
    "الزيارة وجهاً لوجه",
)
