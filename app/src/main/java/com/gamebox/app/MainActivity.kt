
package com.gamebox.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {

    private lateinit var gameList: LinearLayout
    private lateinit var emptyText: TextView

    private val games = mutableListOf<Pair<String, Uri>>()

    private val extensions = listOf(
        "nes", "gb", "gbc", "gba",
        "nds", "iso", "cso", "bin", "cue"
    )

    private val bg = Color.rgb(13, 15, 25)
    private val panel = Color.rgb(27, 31, 48)
    private val purple = Color.rgb(139, 92, 246)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(20, 24, 20, 12)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val logo = TextView(this).apply {
            text = "🎮 GAMEBOX"
            textSize = 30f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
        }

        content.addView(logo)

        content.addView(label(
            "YOUR GAMES. YOUR WORLD.",
            13f, purple
        ))

        val importButton = Button(this).apply {
            text = "+  IMPORT GAME"
            textSize = 16f
            setTextColor(white)
            background = rounded(purple, 18)
            setOnClickListener { importGame() }
        }

        val buttonParams = LinearLayout.LayoutParams(
            -1, 60
        ).apply {
            topMargin = 25
            bottomMargin = 20
        }

        content.addView(importButton, buttonParams)

        content.addView(label(
            "SUPPORTED PLATFORMS", 17f, white
        ))

        val platforms = listOf(
            "NES", "GAME BOY", "GBC", "GBA",
            "NINTENDO DS", "PSP", "PLAYSTATION 1"
        )

        val platformBox = TextView(this).apply {
            text = platforms.joinToString("     •     ")
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(15, 15, 15, 15)
            background = rounded(panel, 14)
        }

        val platformParams = LinearLayout.LayoutParams(
            -1, -2
        ).apply {
            topMargin = 12
            bottomMargin = 25
        }

        content.addView(platformBox, platformParams)

        content.addView(label(
            "MY GAME LIBRARY", 20f, white
        ))

        emptyText = TextView(this).apply {
            text = "🎮\n\nYour library is empty.\nImport your first game!"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(10, 50, 10, 50)
        }

        content.addView(emptyText)

        gameList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(gameList)

        val footer = label(
            "GAMEBOX 1.0  •  ANDROID EDITION",
            11f, Color.GRAY
        )

        footer.gravity = Gravity.CENTER
        footer.setPadding(0, 30, 0, 15)

        content.addView(footer)

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)
    }

    private fun label(
        text: String,
        size: Float,
        color: Int
    ): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun importGame() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(
            requestCode, resultCode, data
        )

        if (requestCode == 100 &&
            resultCode == Activity.RESULT_OK) {

            val uri = data?.data ?: return

            val name = uri.lastPathSegment
                ?.substringAfterLast('/')
                ?: "Unknown game"

            val extension = name
                .substringAfterLast('.', "")
                .lowercase()

            if (extension !in extensions) {
                Toast.makeText(
                    this,
                    "Unsupported game file!",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            if (games.any { it.second == uri }) return

            games.add(name to uri)
            updateLibrary()
        }
    }

    private fun updateLibrary() {
        gameList.removeAllViews()
        emptyText.visibility =
            if (games.isEmpty()) View.VISIBLE else View.GONE

        for ((name, uri) in games) {

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 16, 18, 16)
                background = rounded(panel, 18)
            }

            val title = TextView(this).apply {
                text = "🎮  $name"
                textSize = 16f
                setTextColor(white)
                typeface = Typeface.DEFAULT_BOLD
            }

            val info = TextView(this).apply {
                text = "Game imported successfully"
                textSize = 12f
                setTextColor(Color.LTGRAY)
            }

            val play = Button(this).apply {
                text = "PLAY"
                setTextColor(white)
                background = rounded(purple, 14)
                setOnClickListener {
                    Toast.makeText(
                        this@MainActivity,
                        "Emulator engine will be added in a later step!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            card.addView(title)
            card.addView(info)
            card.addView(play)

            val params = LinearLayout.LayoutParams(
                -1, -2
            ).apply {
                bottomMargin = 15
            }

            gameList.addView(card, params)
        }
    }
}
