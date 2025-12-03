package com.tasya.vehicleloan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val btnBack = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish() // Tutup ResultActivity & kembali ke MainActivity
        }


        // Ambil data dari Intent
        val price = intent.getDoubleExtra("price", 0.0)
        val down = intent.getDoubleExtra("downPayment", 0.0)
        val loanAmount = intent.getDoubleExtra("loanAmount", 0.0)
        val years = intent.getIntExtra("years", 0)
        val rate = intent.getDoubleExtra("annualRate", 0.0)
        val monthlyPayment = intent.getDoubleExtra("monthlyPayment", 0.0)
        val totalPayment = intent.getDoubleExtra("totalPayment", 0.0)
        val totalInterest = intent.getDoubleExtra("totalInterest", 0.0)

        // Format currency (Ringgit Malaysia)
        val nf = NumberFormat.getCurrencyInstance(Locale("ms", "MY"))

        findViewById<TextView>(R.id.tvPrice).text = "Total Price: ${nf.format(price)}"
        findViewById<TextView>(R.id.tvDown).text = "Down Payment: ${nf.format(down)}"
        findViewById<TextView>(R.id.tvLoanAmount).text = "Loan Amount: ${nf.format(loanAmount)}"
        findViewById<TextView>(R.id.tvYearsRate).text = "Loan Term: $years years  •  Rate: $rate% p.a."
        findViewById<TextView>(R.id.tvMonthlyPayment).text = "Monthly Payment: ${nf.format(monthlyPayment)}"
        findViewById<TextView>(R.id.tvTotalPayment).text = "Total Payment: ${nf.format(totalPayment)}"
        findViewById<TextView>(R.id.tvTotalInterest).text = "Total Interest: ${nf.format(totalInterest)}"

        // Back button
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBack)
            .setOnClickListener { finish() }

        // Share button — share a short summary text
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnShare)
            .setOnClickListener {
                val shareText = """
                    Loan Summary:
                    Price: ${nf.format(price)}
                    Down: ${nf.format(down)}
                    Loan: ${nf.format(loanAmount)}
                    Monthly: ${nf.format(monthlyPayment)}
                    Total Pay: ${nf.format(totalPayment)}
                """.trimIndent()

                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                }
                startActivity(Intent.createChooser(shareIntent, "Share loan summary"))
            }
    }
}
