package com.jarvis.assistant.ui.settings

import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.text.Editable
import android.text.TextWatcher
import com.jarvis.assistant.JarvisApp
import com.jarvis.assistant.data.model.GeminiConstants
import com.jarvis.assistant.databinding.ActivityPersonaBinding
import com.jarvis.assistant.util.ThemeManager

class PersonaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPersonaBinding
    private val preferences by lazy { JarvisApp.instance.preferences }

    private var currentSelectedPersona = GeminiConstants.PERSONALITY_ASSISTANT

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityPersonaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ThemeManager.applyDynamicBackground(binding.root)

        setupUI()
        loadInitialState()
        setupListeners()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private data class PersonaOption(
        val key: String,
        val card: View,
        val radio: RadioButton,
        val displayName: String,
        val voice: String
    )

    private val options by lazy {
        listOf(
            PersonaOption(GeminiConstants.PERSONALITY_ASSISTANT, binding.cardPersonaJarvis, binding.rbSelectJarvis, "Jarvis Pro", "Charon"),
            PersonaOption(GeminiConstants.PERSONALITY_GIRLFRIEND, binding.cardPersonaGirlfriend, binding.rbSelectGirlfriend, "Ayla", "Aoede"),
            PersonaOption(GeminiConstants.PERSONALITY_BOYFRIEND, binding.cardPersonaBoyfriend, binding.rbSelectBoyfriend, "Faizan", "Fenrir"),
            PersonaOption(GeminiConstants.PERSONALITY_BROTHER, binding.cardPersonaBrother, binding.rbSelectBrother, "VG Brother", "Puck"),
            PersonaOption(GeminiConstants.PERSONALITY_VG2, binding.cardPersonaVg2, binding.rbSelectVg2, "VG2 AI★", "Puck"),
            PersonaOption(GeminiConstants.PERSONALITY_VG2_ULTIMATE, binding.cardPersonaVg2Ultimate, binding.rbSelectVg2Ultimate, "VG2 AI★", "Puck"),
            PersonaOption(GeminiConstants.PERSONALITY_ZERO, binding.cardPersonaZero, binding.rbSelectZero, "Zero", "Charon"),
            PersonaOption(GeminiConstants.PERSONALITY_FOCUS, binding.cardPersonaFocus, binding.rbSelectFocus, "VG Focus Core", "Charon"),
            PersonaOption(GeminiConstants.PERSONALITY_TECHGPT_X, binding.cardPersonaTechGpt, binding.rbSelectTechGpt, "VGFaizan001", "Puck")
        )
    }

    private fun optionFor(key: String) = options.firstOrNull { it.key == key } ?: options.first()

    private fun loadInitialState() {
        val current = when (val saved = preferences.personality) {
            GeminiConstants.PERSONALITY_COMPANION -> GeminiConstants.PERSONALITY_GIRLFRIEND
            GeminiConstants.PERSONALITY_PROFESSIONAL -> GeminiConstants.PERSONALITY_FOCUS
            else -> saved
        }
        selectPersona(optionFor(current).key, updateVoiceDefault = false)

        binding.etUserName.setText(preferences.userName.ifBlank { "VGFaizan001" })

        selectVoice(preferences.voice)
        updatePersonaPreview()
        binding.scrollPersona.post { binding.scrollPersona.scrollTo(0, 0) }
    }

    private fun setupListeners() {
        binding.etUserName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = updatePersonaPreview()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        options.forEach { option ->
            option.card.setOnClickListener { selectPersona(option.key, updateVoiceDefault = true) }
        }
        binding.btnActivatePersona.setOnClickListener {
            saveAndActivate()
        }
    }

    private fun selectPersona(personaKey: String, updateVoiceDefault: Boolean) {
        currentSelectedPersona = personaKey
        options.forEach { it.radio.isChecked = it.key == personaKey }
        if (updateVoiceDefault) selectVoice(optionFor(personaKey).voice)
        updatePersonaPreview()
    }

    private fun updatePersonaPreview() {
        val persona = optionFor(currentSelectedPersona).displayName
        val operator = binding.etUserName.text?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: "VGFaizan001"
        binding.tvPersonaPreview.text = "$persona · ${getSelectedVoice()}"
        binding.tvPersonaGreeting.text = "Ready to help, $operator."
    }

    private fun selectVoice(voiceName: String) {
        when (voiceName.lowercase()) {
            "aoede" -> binding.rbVoiceAoede.isChecked = true
            "kore" -> binding.rbVoiceKore.isChecked = true
            "fenrir" -> binding.rbVoiceFenrir.isChecked = true
            "puck" -> binding.rbVoicePuck.isChecked = true
            "charon" -> binding.rbVoiceCharon.isChecked = true
            else -> binding.rbVoicePuck.isChecked = true
        }
    }

    private fun getSelectedVoice(): String {
        return when {
            binding.rbVoiceAoede.isChecked -> "Aoede"
            binding.rbVoiceKore.isChecked -> "Kore"
            binding.rbVoiceFenrir.isChecked -> "Fenrir"
            binding.rbVoiceCharon.isChecked -> "Charon"
            else -> "Puck"
        }
    }

    private fun saveAndActivate() {
        val userName = binding.etUserName.text?.toString()?.trim()
        if (!userName.isNullOrBlank()) {
            preferences.userName = userName
        } else {
            preferences.userName = "VGFaizan001"
        }

        val voice = getSelectedVoice()
        preferences.voice = voice
        preferences.personality = currentSelectedPersona

        val personaDisplayName = optionFor(currentSelectedPersona).displayName

        Toast.makeText(
            this,
            "Activated: $personaDisplayName with $voice Voice",
            Toast.LENGTH_LONG
        ).show()

        finish()
    }
}
