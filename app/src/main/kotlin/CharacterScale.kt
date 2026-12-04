// ضع الملف في app/src/main/java/<your/package>/ وأضف سطر package في أوله.
import android.view.View
import java.util.WeakHashMap

/** Scale factors: outside battle = +50%, inside battle = +100%. */
object CharacterScale {
    const val MENU = 1.5f
    const val BATTLE = 2.0f

    private val originalSizes = WeakHashMap<View, Pair<Int, Int>>()

    /** Multiplies the view's ORIGINAL size (safe to call many times, never compounds). */
    fun apply(view: View, factor: Float) {
        val lp = view.layoutParams ?: return
        val (w, h) = originalSizes.getOrPut(view) { lp.width to lp.height }
        if (w > 0) lp.width = (w * factor).toInt()
        if (h > 0) lp.height = (h * factor).toInt()
        view.layoutParams = lp
    }
}
