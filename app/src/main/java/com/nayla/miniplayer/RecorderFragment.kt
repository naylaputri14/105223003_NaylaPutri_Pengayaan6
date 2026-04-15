package com.nayla.miniplayer

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import java.io.File

class RecorderFragment : Fragment(R.layout.fragment_recorder) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private lateinit var path: String
    private var isRecording = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        path = "${requireContext().externalCacheDir?.absolutePath}/rekaman.mp4"
        val btnRekam = view.findViewById<Button>(R.id.btnRekam)
        val btnPutar = view.findViewById<Button>(R.id.btnPutar)

        btnRekam.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 101)
                return@setOnClickListener
            }
            if (!isRecording) startRecording() else stopRecording()
            isRecording = !isRecording
            btnRekam.text = if (isRecording) "Stop" else "Rekam"
        }

        btnPutar.setOnClickListener {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                start()
                setOnCompletionListener { release() }
            }
        }
    }

    private fun startRecording() {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(path)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            prepare()
            start()
        }
    }

    private fun stopRecording() {
        recorder?.apply { stop(); release() }
        recorder = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recorder?.release()
        player?.release()
    }
}