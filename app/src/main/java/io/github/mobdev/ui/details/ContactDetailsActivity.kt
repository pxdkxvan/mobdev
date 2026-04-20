package io.github.mobdev.ui.details

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import io.github.mobdev.R
import io.github.mobdev.constants.ContactExtras
import io.github.mobdev.data.Contact

import io.github.mobdev.R.layout.activity_contact_details

class ContactDetailsActivity : AppCompatActivity() {

    private lateinit var nameView: TextView
    private lateinit var phoneView: TextView
    private lateinit var emailView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(activity_contact_details)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        bindViews()
        renderContact()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun bindViews() {
        nameView = findViewById(R.id.tvContactName)
        phoneView = findViewById(R.id.tvPhoneValue)
        emailView = findViewById(R.id.tvEmailValue)
    }

    private fun renderContact() {

        val name = intent.getStringExtra(ContactExtras.EXTRA_NAME)?.takeUnless(String::isBlank)
            ?: getString(R.string.unknown_contact_name)
        val phone = intent.getStringExtra(ContactExtras.EXTRA_PHONE)?.takeUnless(String::isBlank)
            ?: getString(R.string.value_missing)
        val email = intent.getStringExtra(ContactExtras.EXTRA_EMAIL)?.takeUnless(String::isBlank)
            ?: getString(R.string.value_missing)

        title = name
        nameView.text = name
        phoneView.text = phone
        emailView.text = email
    }

    companion object {
        fun createIntent(context: Context, contact: Contact) =
            Intent(context, ContactDetailsActivity::class.java).apply {
                putExtra(ContactExtras.EXTRA_NAME, contact.name)
                putExtra(ContactExtras.EXTRA_PHONE, contact.phoneNumber)
                putExtra(ContactExtras.EXTRA_EMAIL, contact.email)
            }
    }
}
