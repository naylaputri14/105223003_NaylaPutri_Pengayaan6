package com.nayla.miniplayer

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment

class SoundFragment : Fragment(R.layout.fragment_sound) {
    private var soundPool: SoundPool? = null

    private val sounds = IntArray(3)
    private var isLoaded = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val audioAttr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(audioAttr)
            .build()

        context?.let { ctx ->
            sounds[0] = soundPool!!.load(ctx, R.raw.shoot, 1)
            sounds[1] = soundPool!!.load(ctx, R.raw.boom, 1)
            sounds[2] = soundPool!!.load(ctx, R.raw.coin, 1)
        }

        soundPool?.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) isLoaded = true
        }

        view.findViewById<Button>(R.id.btnFx1).setOnClickListener { play(sounds[0]) }
        view.findViewById<Button>(R.id.btnFx2).setOnClickListener { play(sounds[1]) }
        view.findViewById<Button>(R.id.btnFx3).setOnClickListener { play(sounds[2]) }
    }

    private fun play(soundId: Int) {
        if (isLoaded) {
            soundPool?.play(soundId, 1f, 1f, 1, 0, 1f)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        soundPool?.release()
        soundPool = null
    }
}