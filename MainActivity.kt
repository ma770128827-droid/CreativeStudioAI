package com.creativestudio.ai

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(13,17,27)
    private val panel = Color.rgb(25,32,47)
    private val accent = Color.rgb(145,128,255)
    private lateinit var video: VideoView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 30)
            setBackgroundColor(bg)
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(label("✦ CREATIVE STUDIO AI", 25, Color.WHITE, true))
        page.addView(label("استوديو المونتاج والتصميم", 17, accent, true))
        page.addView(label("نسخة أندرويد تجريبية • واجهة أولية", 12, Color.LTGRAY))

        val pick = button("اختيار فيديو من الهاتف")
        page.addView(pick)
        video = VideoView(this)
        page.addView(video, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(190)
        ).apply { topMargin = dp(12) })
        pick.setOnClickListener {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type = "video/*"
            }
            startActivityForResult(i, 42)
        }

        page.addView(section("تحسين الفيديو"))
        page.addView(label("الدقة المستهدفة", 13, Color.LTGRAY))
        val quality = Spinner(this)
        quality.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            listOf("4K Ultra HD (مخطط)", "1080p Full HD (مخطط)", "2K (مخطط)"))
        page.addView(quality)

        page.addView(section("الفلاتر والمؤثرات"))
        val features = listOf(
            "وضوح التفاصيل", "تحسين الألوان", "إزالة التشويش",
            "تثبيت الفيديو", "تحسين الوجوه", "تحسين الصوت",
            "فلاتر سينمائية", "Glow وتوهج", "Glitch وVHS",
            "انتقالات", "Slow Motion", "زوم وحركة"
        )
        val checks = mutableListOf<CheckBox>()
        features.forEach { name ->
            val c = CheckBox(this).apply {
                text = name; textSize = 15f; setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(accent)
                isChecked = name in listOf("وضوح التفاصيل","تحسين الألوان","إزالة التشويش","تثبيت الفيديو","تحسين الوجوه","تحسين الصوت")
            }
            checks.add(c); page.addView(c)
        }

        page.addView(section("التصميم والتصدير"))
        page.addView(label("مخطط لإضافة: طبقات متعددة، نصوص عربية، قوالب Shorts وTikTok، موسيقى، صور مصغرة، شعارات وتصدير الفيديو.", 13, Color.LTGRAY))
        val save = button("حفظ اختيارات التجربة")
        page.addView(save)
        status = label("الحالة: يمكنك اختيار فيديو ومعاينته. معالجة الفيديو والفلاتر والتصدير الفعلي غير مفعّلة في هذه النسخة.", 12, Color.rgb(190,200,218))
        status.setPadding(12, dp(12), 12, dp(12))
        status.setBackgroundColor(panel)
        page.addView(status)
        save.setOnClickListener {
            val selected = checks.filter { it.isChecked }.joinToString("، ") { it.text }
            status.text = "تم حفظ اختياراتك لهذه الجلسة: $selected\nملاحظة: هذه عناصر واجهة فقط، وليست معالجة فيديو فعلية بعد."
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 42 && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri: Uri ->
                video.setVideoURI(uri); video.setOnPreparedListener { it.isLooping = true; video.start() }
                status.text = "تم اختيار الفيديو ومعاينته محليًا. لم يتم رفعه أو تعديله."
            }
        }
    }

    private fun section(s: String) = label(s, 18, Color.WHITE, true).apply {
        setPadding(0, dp(22), 0, dp(8))
    }
    private fun label(s: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = s; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(5), 0, dp(5))
        }
    private fun button(s: String) = Button(this).apply {
        text = s; setTextColor(Color.WHITE); textSize = 14f
        setBackgroundColor(accent)
        isAllCaps = false
        val p = LinearLayout.LayoutParams(-1, dp(50)); p.topMargin = dp(14)
        layoutParams = p
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
