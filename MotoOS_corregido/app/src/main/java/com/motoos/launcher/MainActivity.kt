package com.motoos.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 24)
    private val panel = Color.rgb(18, 27, 45)
    private val blue = Color.rgb(53, 200, 255)
    private val orange = Color.rgb(255, 145, 65)
    private lateinit var root: LinearLayout
    private lateinit var appGrid: GridLayout
    private lateinit var search: EditText
    private lateinit var appScroll: ScrollView
    private var allApps: List<android.content.pm.ApplicationInfo> = emptyList()
    private var showingApps = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        allApps = loadApps()
        showHome()
    }

    private fun loadApps(): List<android.content.pm.ApplicationInfo> {
        val pm = packageManager
        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase(Locale.getDefault()) }
    }

    private fun rounded(color: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            setStroke(1, Color.argb(35, 255, 255, 255))
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun showHome() {
        showingApps = false
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(34), dp(22), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 13, 24), Color.rgb(13, 27, 48), Color.rgb(22, 19, 39))
            )
        }

        val brand = text("MotoOS", 17f, blue, true)
        root.addView(brand)

        val spacer = View(this)
        root.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))

        val time = text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()), 58f, Color.WHITE, true)
        root.addView(time)
        val date = text(SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "CL")).format(Date()), 15f, 0xFFB9C7D9.toInt())
        date.setPadding(2, 0, 0, dp(22))
        root.addView(date)

        val searchCard = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            background = rounded(panel, 28f)
            setPadding(dp(16), dp(4), dp(16), dp(4))
        }
        search = EditText(this).apply {
            hint = "Buscar aplicaciones..."
            setHintTextColor(0xFF8A9AB0.toInt())
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            background = null
            isFocusable = true
            setOnFocusChangeListener { _, hasFocus -> if (hasFocus) showAppDrawer() }
        }
        searchCard.addView(search, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(searchCard)

        val quickLabel = text("ACCESOS RÁPIDOS", 11f, 0xFF8A9AB0.toInt(), true)
        quickLabel.setPadding(2, dp(25), 0, dp(12))
        root.addView(quickLabel)

        val quick = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val favorites = listOf("Teléfono" to "tel:", "Mensajes" to "sms:", "Cámara" to "camera", "Ajustes" to "settings")
        favorites.forEach { (label, key) ->
            val item = TextView(this).apply {
                text = when (key) { "tel:" -> "☎"; "sms:" -> "✉"; "camera" -> "◎"; else -> "⚙" } + "\n" + label
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(Color.WHITE)
                background = rounded(panel, 22f)
                setPadding(dp(10), dp(14), dp(10), dp(14))
                setOnClickListener { launchShortcut(key) }
            }
            val lp = LinearLayout.LayoutParams(0, dp(82), 1f)
            lp.setMargins(dp(4), 0, dp(4), 0)
            quick.addView(item, lp)
        }
        root.addView(quick)

        val bottom = text("Desliza hacia arriba o toca el buscador para ver tus apps", 12f, 0xFF8293AA.toInt())
        bottom.gravity = Gravity.CENTER
        bottom.setPadding(0, dp(24), 0, dp(8))
        root.addView(bottom)

        root.setOnTouchListener(object : View.OnTouchListener {
            private var startY = 0f
            override fun onTouch(v: View?, event: android.view.MotionEvent): Boolean {
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> { startY = event.y; return true }
                    android.view.MotionEvent.ACTION_UP -> {
                        if (startY - event.y > dp(45)) showAppDrawer()
                        return true
                    }
                }
                return true
            }
        })
        setContentView(root)
    }

    private fun launchShortcut(key: String) {
        val intent = when (key) {
            "tel:" -> Intent(Intent.ACTION_DIAL)
            "sms:" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING)
            "camera" -> Intent("android.media.action.IMAGE_CAPTURE")
            else -> Intent(android.provider.Settings.ACTION_SETTINGS)
        }
        try { startActivity(intent) } catch (_: Exception) {
            Toast.makeText(this, "No se encontró esa aplicación", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppDrawer(filter: String = "") {
        showingApps = true
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(26), dp(18), dp(12))
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = text("Todas las apps", 25f, Color.WHITE, true)
        header.addView(title, LinearLayout.LayoutParams(0, dp(48), 1f))
        val close = text("✕", 22f, orange, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { showHome() }
        }
        header.addView(close, LinearLayout.LayoutParams(dp(44), dp(44)))
        root.addView(header)

        val input = EditText(this).apply {
            hint = "Buscar..."
            setHintTextColor(0xFF8A9AB0.toInt())
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            background = rounded(panel, 24f)
            setPadding(dp(16), 0, dp(16), 0)
            setText(filter)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, dp(50)).apply { topMargin = dp(12); bottomMargin = dp(14) })

        appScroll = ScrollView(this)
        appGrid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = false }
        appScroll.addView(appGrid)
        root.addView(appScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { populateApps(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        populateApps(filter)
    }

    private fun populateApps(filter: String) {
        if (!::appGrid.isInitialized) return
        appGrid.removeAllViews()
        val matches = allApps.filter {
            packageManager.getApplicationLabel(it).toString().contains(filter, ignoreCase = true)
        }
        matches.forEach { info ->
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(10), dp(3), dp(10))
                setOnClickListener {
                    packageManager.getLaunchIntentForPackage(info.packageName)?.let { startActivity(it) }
                }
            }
            val icon = android.widget.ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(info))
                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            }
            cell.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
            val label = text(packageManager.getApplicationLabel(info).toString(), 11f, Color.WHITE)
            label.gravity = Gravity.CENTER
            label.maxLines = 2
            label.ellipsize = android.text.TextUtils.TruncateAt.END
            cell.addView(label, LinearLayout.LayoutParams(-1, dp(34)))
            appGrid.addView(cell, GridLayout.LayoutParams().apply {
                width = 0
                height = dp(92)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
    }

    override fun onBackPressed() {
        if (showingApps) showHome() else super.onBackPressed()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
