package hu.android.foci

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import hu.android.foci.data.FootballMatch
import kotlinx.android.synthetic.main.activity_details.*
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class DetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val match = intent.getSerializableExtra(MainActivity.KEY_MATCH_DETAILS) as FootballMatch

        tvDetailsName.text = match.name
        tvDetailsStadium.text = match.stadium
        tvDetailsDate.text = match.date

        if (match.winner.isEmpty()) {
            tvDetailsWinner.text = getString(R.string.no_winner_yet)
        } else {
            tvDetailsWinner.text = match.winner
        }

        if (match.watched) {
            tvDetailsWatched.text = getString(R.string.yes)
        } else {
            tvDetailsWatched.text = getString(R.string.no)
        }

        showCountdown(match.date)
    }

    private fun showCountdown(dateText: String) {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val matchDate: Date?
        try {
            matchDate = format.parse(dateText)
        } catch (e: ParseException) {
            tvCountdown.visibility = View.GONE
            return
        }

        val today = format.parse(format.format(Date()))

        if (matchDate == null || today == null) {
            tvCountdown.visibility = View.GONE
            return
        }

        val diffMillis = matchDate.time - today.time
        val days = Math.round(diffMillis / (1000.0 * 60 * 60 * 24)).toInt()

        if (days == 0) {
            tvCountdown.text = getString(R.string.countdown_today)
        } else if (days > 0) {
            tvCountdown.text = getString(R.string.countdown_future, days)
        } else {
            tvCountdown.text = getString(R.string.countdown_past, -days)
        }
    }
}
