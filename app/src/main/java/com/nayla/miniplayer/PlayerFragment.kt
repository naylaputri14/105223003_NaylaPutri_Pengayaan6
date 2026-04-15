package com.nayla.miniplayer

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment

class PlayerFragment : Fragment(R.layout.fragment_player) {
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var seekBar: SeekBar
    private lateinit var tvCurrent: TextView
    private lateinit var tvDurasi: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        seekBar = view.findViewById(R.id.seekBar)
        tvCurrent = view.findViewById(R.id.tvCurrent)
        tvDurasi = view.findViewById(R.id.tvDurasi)

        context?.let { ctx ->
            mediaPlayer = MediaPlayer.create(ctx, R.raw.lagu_utama)

            mediaPlayer?.let { mp ->
                val musicDuration = mp.duration
                seekBar.max = musicDuration
                tvDurasi.text = formatWaktu(musicDuration)
            }
        }

        view.findViewById<Button>(R.id.btnPlay).setOnClickListener {
            mediaPlayer?.start()
            updateSeekBar()
        }

        view.findViewById<Button>(R.id.btnPause).setOnClickListener {
            mediaPlayer?.pause()
        }

        view.findViewById<Button>(R.id.btnStop).setOnClickListener {
            stopAudio()
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (fromUser) {
                    mediaPlayer?.seekTo(p)
                }
                tvCurrent.text = formatWaktu(p)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun updateSeekBar() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                seekBar.progress = it.currentPosition
                handler.postDelayed({ updateSeekBar() }, 1000)
            }
        }
    }

    private fun stopAudio() {
        mediaPlayer?.apply {
            stop()
            prepare()
            seekTo(0)
        }
        seekBar.progress = 0
        tvCurrent.text = "0:00"
    }

    private fun formatWaktu(ms: Int): String {
        val detikTotal = ms / 1000
        val menit = detikTotal / 60
        val detik = detikTotal % 60
        return "%d:%02d".format(menit, detik)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
        mediaPlayer?.release()
        mediaPlayer = null
    }
}