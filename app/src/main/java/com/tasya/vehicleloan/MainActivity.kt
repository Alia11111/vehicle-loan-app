package com.tasya.vehicleloan

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tasya.vehicleloan.databinding.ActivityMainBinding
import kotlin.math.pow
import android.view.Menu
import android.view.MenuItem
import com.google.android.material.appbar.MaterialToolbar
import android.widget.ScrollView


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set toolbar as action bar so menu appears
        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        setSupportActionBar(toolbar)


        binding.btnCalculate.setOnClickListener { onCalculateClicked() }
        binding.btnReset.setOnClickListener { resetFields() }
        binding.tvAbout.setOnClickListener {
            Toast.makeText(this, "Vehicle Loan App v1.0", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {

            // Bila tekan Home → scroll to top
            R.id.nav_home -> {
                val scrollView = findViewById<ScrollView>(R.id.mainScroll)
                scrollView.smoothScrollTo(0, 0)
                true
            }

            // Bila tekan About → buka AboutActivity
            R.id.nav_about -> {
                val intent = Intent(this, AboutActivity::class.java)
                startActivity(intent)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }



    private fun onCalculateClicked() {
        // Disable button to avoid double taps
        binding.btnCalculate.isEnabled = false

        // Sembunyikan keyboard & clear fokus
        hideKeyboard()
        binding.root.clearFocus()

        calculateLoan()

        // Re-enable (keputusan / navigation biasanya cepat)
        binding.btnCalculate.isEnabled = true
    }

    private fun calculateLoan() {
        // Ambil dan bersihkan input
        val priceStr = binding.etVehiclePrice.text.toString().trim()
        val downStr = binding.etDownPayment.text.toString().trim()
        val yearsStr = binding.etLoanYears.text.toString().trim()
        val rateStr = binding.etInterestRate.text.toString().trim()

        // Simple validation
        if (priceStr.isEmpty() || downStr.isEmpty() || yearsStr.isEmpty() || rateStr.isEmpty()) {
            Toast.makeText(this, "Sila isi semua ruangan.", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull()
        val downPayment = downStr.toDoubleOrNull()
        val years = yearsStr.toIntOrNull()
        val rate = rateStr.toDoubleOrNull()

        if (price == null || downPayment == null || years == null || rate == null) {
            Toast.makeText(this, "Sila masukkan nilai nombor yang sah.", Toast.LENGTH_SHORT).show()
            return
        }

        if (price <= 0.0) {
            Toast.makeText(this, "Harga kenderaan mesti lebih daripada 0.", Toast.LENGTH_SHORT).show()
            return
        }
        if (downPayment < 0.0) {
            Toast.makeText(this, "Down payment tidak boleh negatif.", Toast.LENGTH_SHORT).show()
            return
        }
        if (downPayment >= price) {
            Toast.makeText(this, "Down payment >= harga — tiada pinjaman diperlukan.", Toast.LENGTH_SHORT).show()
            return
        }
        if (years <= 0) {
            Toast.makeText(this, "Tempoh pinjaman mesti lebih daripada 0 tahun.", Toast.LENGTH_SHORT).show()
            return
        }
        if (rate < 0.0) {
            Toast.makeText(this, "Kadar faedah tidak boleh negatif.", Toast.LENGTH_SHORT).show()
            return
        }

        // Pengiraan: gunakan formula anuiti untuk bayaran bulanan
        // Simple Interest Formula
        val loanAmount = price - downPayment
        val totalInterest = loanAmount * (rate / 100) * years
        val totalPayment = loanAmount + totalInterest
        val monthlyPayment = totalPayment / (years * 12)



        // Hantar data ke ResultActivity (tidak diformat — format di ResultActivity)
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("price", price)
            putExtra("downPayment", downPayment)
            putExtra("loanAmount", loanAmount)
            putExtra("years", years)
            putExtra("annualRate", rate)
            putExtra("monthlyPayment", monthlyPayment)
            putExtra("totalPayment", totalPayment)
            putExtra("totalInterest", totalInterest)
        }
        startActivity(intent)
    }

    private fun resetFields() {
        binding.etVehiclePrice.text?.clear()
        binding.etDownPayment.text?.clear()
        binding.etLoanYears.text?.clear()
        binding.etInterestRate.text?.clear()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        currentFocus?.let { v ->
            imm?.hideSoftInputFromWindow(v.windowToken, 0)
        }
    }
}
