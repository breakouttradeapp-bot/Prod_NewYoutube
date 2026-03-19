package com.tubeboost.ai.ui.privacy

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.tubeboost.ai.databinding.ActivityPrivacyPolicyBinding

class PrivacyPolicyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrivacyPolicyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPrivacyPolicyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Privacy Policy"
        }

        binding.tvPrivacyContent.text = getPrivacyPolicyText()
    }

    private fun getPrivacyPolicyText(): String = """
TubeBoost AI – Privacy Policy

Last updated: ${java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.US).format(java.util.Date())}

1. INFORMATION WE COLLECT
TubeBoost AI collects the YouTube video topics you enter to generate SEO content. We do not collect personal identification information.

2. HOW WE USE YOUR INFORMATION
The topics you enter are sent to our secure backend server, which communicates with AI services to generate YouTube tags, hashtags, and descriptions. Your inputs are not stored permanently.

3. ADVERTISING
We use Google AdMob to display advertisements. AdMob may collect device identifiers and usage data as described in Google's Privacy Policy (policies.google.com/privacy).

4. DATA SECURITY
Your data is transmitted over HTTPS encrypted connections. Our backend does not store your queries after generating results.

5. THIRD-PARTY SERVICES
- Google AdMob: For displaying advertisements
- Groq AI: For content generation (your topic is processed by Groq's API)

6. CHILDREN'S PRIVACY
TubeBoost AI is not directed to children under 13. We do not knowingly collect data from children.

7. CHANGES TO THIS POLICY
We may update this policy periodically. Continued use of the app constitutes acceptance of any changes.

8. CONTACT US
For privacy concerns, contact us at: privacy@tubeboost.ai

By using TubeBoost AI, you agree to this Privacy Policy.
    """.trimIndent()

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
