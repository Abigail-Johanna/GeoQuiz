package com.example.geoquiz

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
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
    }

    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var cheatButton: Button
    private lateinit var prevButton: ImageButton
    private lateinit var nextButton: ImageButton
    private lateinit var questionTextView: TextView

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
        }

        questionTextView = findViewById(R.id.question_text_view)

        trueButton = findViewById(R.id.true_button)
        falseButton = findViewById(R.id.false_button)
        cheatButton = findViewById(R.id.cheat_button)
        prevButton = findViewById(R.id.prev_button)
        nextButton = findViewById(R.id.next_button)

        questionTextView.setOnClickListener {
            currentIndex = (currentIndex + 1) % questionBank.size
            updateQuestion()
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
        }

        nextButton.setOnClickListener {
            currentIndex = (currentIndex + 1) % questionBank.size
            updateQuestion()
        }

        updateQuestion()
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
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause() called")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.i(TAG, "onSaveInstanceState")
        outState.putInt(KEY_INDEX, currentIndex)
        outState.putBooleanArray(KEY_ANSWERED, answeredQuestions)
        outState.putBooleanArray(KEY_CHEATED, cheatedQuestions)
        outState.putInt(KEY_SCORE, score)
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop() called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy() called")
    }
    private fun updateQuestion() {
        val questionTextResId = questionBank[currentIndex].textResId
        questionTextView.setText(questionTextResId)
        val isAnswered = answeredQuestions[currentIndex]
        trueButton.isEnabled = !isAnswered
        falseButton.isEnabled = !isAnswered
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

        if (answeredQuestions.all { it }) {
            val percentage = (score.toDouble() / questionBank.size) * 100
            val scoreString = getString(R.string.quiz_score, percentage)
            Toast.makeText(this, scoreString, Toast.LENGTH_LONG).show()
        }
    }
}
