package hu.android.foci

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import hu.android.foci.data.AppDatabase
import hu.android.foci.data.FootballMatch
import kotlinx.android.synthetic.main.activity_stats.*

class StatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        chartWins.setEntryLabelTextSize(12f)
        chartWins.setEntryLabelColor(Color.BLACK)
        chartWins.description.isEnabled = false
        chartWins.centerText = getString(R.string.chart_center)

        Thread {
            val matches = AppDatabase.getInstance(this).matchDao().findAllByDate()
            runOnUiThread {
                updateChart(matches)
            }
        }.start()
    }

    private fun updateChart(matches: List<FootballMatch>) {
        val wins = HashMap<String, Int>()
        for (match in matches) {
            if (match.winner.isNotEmpty()) {
                val count = wins[match.winner] ?: 0
                wins[match.winner] = count + 1
            }
        }

        if (wins.isEmpty()) {
            chartWins.visibility = View.GONE
            tvNoData.visibility = View.VISIBLE
            return
        }

        val entries = ArrayList<PieEntry>()
        for ((team, count) in wins) {
            entries.add(PieEntry(count.toFloat(), team))
        }

        val dataSet = PieDataSet(entries, getString(R.string.chart_label))
        dataSet.setDrawIcons(false)
        dataSet.sliceSpace = 3f
        dataSet.selectionShift = 5f

        val colors = ArrayList<Int>()
        for (c in ColorTemplate.MATERIAL_COLORS) {
            colors.add(c)
        }
        for (c in ColorTemplate.PASTEL_COLORS) {
            colors.add(c)
        }
        dataSet.colors = colors

        val data = PieData(dataSet)
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.BLACK)
        data.setValueFormatter { value, _, _, _ -> value.toInt().toString() }

        chartWins.data = data
        chartWins.highlightValues(null)
        chartWins.invalidate()
    }
}
