package com.example.focusflow

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PomodoroActivity : AppCompatActivity() {

    private lateinit var timerText: TextView
    private lateinit var modeText: TextView
    private lateinit var sessionsText: TextView
    private lateinit var startPauseButton: Button

    private var timer: CountDownTimer? = null
    private var selectedDuration = 25 * 60 * 1000L
    private var timeLeft = selectedDuration
    private var isRunning = false
    private var completedSessions = 0
    private var currentMode = "FOCUS SESSION"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pomodoro)

        timerText = findViewById(R.id.txtTimer)
        modeText = findViewById(R.id.txtTimerMode)
        sessionsText = findViewById(R.id.txtSessions)
        startPauseButton = findViewById(R.id.btnStartPause)

        findViewById<Button>(R.id.btnFocusMode).setOnClickListener {
            selectMode("FOCUS SESSION", 25)
        }

        findViewById<Button>(R.id.btnShortBreak).setOnClickListener {
            selectMode("SHORT BREAK", 5)
        }

        findViewById<Button>(R.id.btnLongBreak).setOnClickListener {
            selectMode("LONG BREAK", 15)
        }

        startPauseButton.setOnClickListener {
            if (isRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        findViewById<Button>(R.id.btnResetTimer).setOnClickListener {
            resetTimer()
        }

        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            finish()
        }

        updateTimerDisplay()
    }

    private fun selectMode(mode: String, minutes: Int) {
        timer?.cancel()
        isRunning = false

        currentMode = mode
        selectedDuration = minutes * 60 * 1000L
        timeLeft = selectedDuration

        startPauseButton.text = "Start"
        modeText.text = currentMode
        updateTimerDisplay()
    }

    private fun startTimer() {
        timer?.cancel()

        isRunning = true
        startPauseButton.text = "Pause"

        timer = object : CountDownTimer(timeLeft, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                timeLeft = millisUntilFinished
                updateTimerDisplay()
            }

            override fun onFinish() {
                timeLeft = 0
                isRunning = false
                startPauseButton.text = "Start"
                updateTimerDisplay()

                if (currentMode == "FOCUS SESSION") {
                    completedSessions++
                    sessionsText.text =
                        "Completed focus sessions: $completedSessions"
                }

                Toast.makeText(
                    this@PomodoroActivity,
                    "$currentMode completed!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }.start()
    }

    private fun pauseTimer() {
        timer?.cancel()
        isRunning = false
        startPauseButton.text = "Resume"
    }

    private fun resetTimer() {
        timer?.cancel()
        isRunning = false
        timeLeft = selectedDuration
        startPauseButton.text = "Start"
        updateTimerDisplay()
    }

    private fun updateTimerDisplay() {
        val minutes = (timeLeft / 1000) / 60
        val seconds = (timeLeft / 1000) % 60

        timerText.text = String.format(
            java.util.Locale.getDefault(),
            "%02d:%02d",
            minutes,
            seconds
        )
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
