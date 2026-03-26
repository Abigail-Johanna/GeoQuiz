package com.example.geoquiz

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "QuizActivity"
        private const val KEY_INDEX = "index"
        private const val KEY_ANSWERED = "answered"
        private const val KEY_SCORE = "score"
        private const val KEY_CHEATED = "cheated"
        private const val REQUEST_CODE_CHEAT = 0
        private const val TIME_PER_QUESTION = 10000L // 10秒每题
    }

    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var cheatButton: Button
    private lateinit var prevButton: Button
    private lateinit var nextButton: Button
    private lateinit var homeButton: Button
    private lateinit var questionTextView: TextView
    private lateinit var scoreTextView: TextView
    private lateinit var timerTextView: TextView

    private var timer: CountDownTimer? = null
    private var timeRemaining = TIME_PER_QUESTION
    private var isTimerRunning = false

    private val questionBank = listOf(
        Questions(R.string.question_australia, true),
        Questions(R.string.question_oceans, true),
        Questions(R.string.question_mideast, false),
        Questions(R.string.question_africa, false),
        Questions(R.string.question_americas, true),
        Questions(R.string.question_asia, true)
    )

    private var currentIndex = 0
    private var answeredQuestions = BooleanArray(questionBank.size)
    private var cheatedQuestions = BooleanArray(questionBank.size)
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate(Bundle) called")
        setContentView(R.layout.activity_quiz)

        if (savedInstanceState != null) {
            currentIndex = savedInstanceState.getInt(KEY_INDEX, 0)
            answeredQuestions = savedInstanceState.getBooleanArray(KEY_ANSWERED) ?: BooleanArray(questionBank.size)
            cheatedQuestions = savedInstanceState.getBooleanArray(KEY_CHEATED) ?: BooleanArray(questionBank.size)
            score = savedInstanceState.getInt(KEY_SCORE, 0)
            timeRemaining = savedInstanceState.getLong("time_remaining", TIME_PER_QUESTION)
        }

        questionTextView = findViewById(R.id.question_text_view)
        scoreTextView = findViewById(R.id.score_text_view)
        timerTextView = findViewById(R.id.timer_text_view)

        trueButton = findViewById(R.id.true_button)
        falseButton = findViewById(R.id.false_button)
        cheatButton = findViewById(R.id.cheat_button)
        prevButton = findViewById(R.id.prev_button)
        nextButton = findViewById(R.id.next_button)
        homeButton = findViewById(R.id.home_button)

        questionTextView.setOnClickListener {
            currentIndex = (currentIndex + 1) % questionBank.size
            updateQuestion()
            resetTimer()
        }

        trueButton.setOnClickListener {
            checkAnswer(true)
        }

        falseButton.setOnClickListener {
            checkAnswer(false)
        }

        cheatButton.setOnClickListener {
            val answerIsTrue = questionBank[currentIndex].isAnswerTrue
            val intent = CheatActivity.newIntent(this, answerIsTrue)
            startActivityForResult(intent, REQUEST_CODE_CHEAT)
        }

        prevButton.setOnClickListener {
            currentIndex = (currentIndex - 1 + questionBank.size) % questionBank.size
            updateQuestion()
            resetTimer()
        }

        nextButton.setOnClickListener {
            currentIndex = (currentIndex + 1) % questionBank.size
            updateQuestion()
            resetTimer()
        }

        updateQuestion()
        updateScoreDisplay()
        startTimer()
        
        homeButton.setOnClickListener {
            finish() // 返回主界面
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) {
            return
        }

        if (requestCode == REQUEST_CODE_CHEAT) {
            val cheated = data?.let { CheatActivity.wasAnswerShown(it) } ?: false
            if (cheated) {
                cheatedQuestions[currentIndex] = true
                // 作弊后扣分
                if (!answeredQuestions[currentIndex]) {
                    score = maxOf(0, score - 1) // 防止分数变成负数
                    Toast.makeText(this, R.string.cheat_penalty, Toast.LENGTH_SHORT).show()
                }

                // 作弊后自动跳转到下一题
                currentIndex = (currentIndex + 1) % questionBank.size
                answeredQuestions[currentIndex - 1] = true // 标记上一题为已回答
                updateQuestion()
                resetTimer()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart() called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume() called")
        if (!answeredQuestions[currentIndex] && !isTimerRunning) {
            startTimer()
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause() called")
        timer?.cancel()
        isTimerRunning = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.i(TAG, "onSaveInstanceState")
        outState.putInt(KEY_INDEX, currentIndex)
        outState.putBooleanArray(KEY_ANSWERED, answeredQuestions)
        outState.putBooleanArray(KEY_CHEATED, cheatedQuestions)
        outState.putInt(KEY_SCORE, score)
        outState.putLong("time_remaining", timeRemaining)
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop() called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy() called")
        timer?.cancel()
    }

    private fun updateQuestion() {
        val questionTextResId = questionBank[currentIndex].textResId
        questionTextView.setText(questionTextResId)
        val isAnswered = answeredQuestions[currentIndex]
        trueButton.isEnabled = !isAnswered
        falseButton.isEnabled = !isAnswered

        updateScoreDisplay()
    }

    private fun updateScoreDisplay() {
        scoreTextView.text = getString(R.string.score_text, score, questionBank.size)
        timerTextView.text = "${timeRemaining / 1000}s"
    }

    private fun checkAnswer(userAnswer: Boolean) {
        answeredQuestions[currentIndex] = true
        trueButton.isEnabled = false
        falseButton.isEnabled = false

        val correctAnswer = questionBank[currentIndex].isAnswerTrue

        val messageResId = if (cheatedQuestions[currentIndex]) {
            R.string.judgment_toast
        } else if (userAnswer == correctAnswer) {
            score++
            R.string.correct_toast
        } else {
            R.string.incorrect_toast
        }

        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show()

        // 取消当前计时器
        timer?.cancel()
        isTimerRunning = false

        if (answeredQuestions.all { it }) {
            val percentage = (score.toDouble() / questionBank.size) * 100
            val scoreString = getString(R.string.quiz_score, percentage)
            Toast.makeText(this, scoreString, Toast.LENGTH_LONG).show()
            
            // 测验完成后延迟一段时间再返回主界面
            Thread.sleep(2000) // 延迟2秒
            finish() // 返回主界面
        } else {
            // 自动跳转到下一题
            currentIndex = (currentIndex + 1) % questionBank.size
            updateQuestion()
            resetTimer()
        }
    }

    private fun startTimer() {
        if (answeredQuestions[currentIndex] || isTimerRunning) {
            return
        }

        timer = object : CountDownTimer(timeRemaining, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeRemaining = millisUntilFinished
                val secondsLeft = (millisUntilFinished / 1000) + 1 // 显示下秒数
                timerTextView.text = "${secondsLeft}s"

                // 根据时间改变颜色，提醒用户
                if (secondsLeft <= 3) {
                    timerTextView.setTextColor(resources.getColor(R.color.error, null))
                } else {
                    timerTextView.setTextColor(resources.getColor(R.color.primary_text, null))
                }
            }

            override fun onFinish() {
                timeRemaining = TIME_PER_QUESTION
                timerTextView.text = "0s"
                timerTextView.setTextColor(resources.getColor(R.color.error, null))

                Toast.makeText(this@MainActivity, R.string.time_up, Toast.LENGTH_SHORT).show()

                // 时间到了自动跳转到下一题
                currentIndex = (currentIndex + 1) % questionBank.size
                updateQuestion()
                resetTimer()
            }
        }
        timer?.start()
        isTimerRunning = true
    }

    private fun resetTimer() {
        timer?.cancel()
        timeRemaining = TIME_PER_QUESTION
        isTimerRunning = false
        startTimer()
    }
}