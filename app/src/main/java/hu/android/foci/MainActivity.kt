package hu.android.foci

import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import com.google.android.material.snackbar.Snackbar
import hu.android.foci.adapter.MatchAdapter
import hu.android.foci.data.AppDatabase
import hu.android.foci.data.FootballMatch
import hu.android.foci.touch.MatchTouchHelperCallback
import kotlinx.android.synthetic.main.activity_main.*
import uk.co.samuelwall.materialtaptargetprompt.MaterialTapTargetPrompt

class MainActivity : AppCompatActivity(), MatchDialog.MatchHandler {
    companion object {
        const val KEY_FIRST = "KEY_FIRST"
        const val KEY_MATCH_TO_EDIT = "KEY_MATCH_TO_EDIT"
        const val KEY_MATCH_DETAILS = "KEY_MATCH_DETAILS"

        const val KEY_SORT_BY_NAME = "KEY_SORT_BY_NAME"
        const val KEY_ONLY_NOT_WATCHED = "KEY_ONLY_NOT_WATCHED"
    }

    private lateinit var adapter: MatchAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(toolbar)
        fab.setOnClickListener {
            MatchDialog().show(supportFragmentManager, "TAG_MATCH")
        }

        initRecyclerView()

        if (isFirstRun()) {
            MaterialTapTargetPrompt.Builder(this@MainActivity)
                    .setTarget(R.id.fab)
                    .setPrimaryText(getString(R.string.prompt_title))
                    .setSecondaryText(getString(R.string.prompt_text))
                    .show()
        }

        saveThatItWasStarted()
    }

    private fun isFirstRun(): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(
                KEY_FIRST, true
        )
    }

    private fun saveThatItWasStarted() {
        PreferenceManager.getDefaultSharedPreferences(this).edit()
                .putBoolean(KEY_FIRST, false)
                .apply()
    }

    private fun isSortByName(): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(KEY_SORT_BY_NAME, false)
    }

    private fun isOnlyNotWatched(): Boolean {
        return PreferenceManager.getDefaultSharedPreferences(this).getBoolean(KEY_ONLY_NOT_WATCHED, false)
    }

    private fun saveSetting(key: String, value: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(this).edit()
                .putBoolean(key, value)
                .apply()
    }

    private fun initRecyclerView() {
        adapter = MatchAdapter(this, emptyList())
        recyclerMatches.adapter = adapter

        val callback = MatchTouchHelperCallback(adapter)
        val touchHelper = ItemTouchHelper(callback)
        touchHelper.attachToRecyclerView(recyclerMatches)

        loadMatches()
    }

    private fun loadMatches() {
        val sortByName = isSortByName()
        val onlyNotWatched = isOnlyNotWatched()

        Thread {
            val dao = AppDatabase.getInstance(this).matchDao()
            val matches = if (onlyNotWatched) {
                if (sortByName) dao.findNotWatchedByName() else dao.findNotWatchedByDate()
            } else {
                if (sortByName) dao.findAllByName() else dao.findAllByDate()
            }

            runOnUiThread {
                adapter.setMatches(matches)
            }
        }.start()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        if (isSortByName()) {
            menu.findItem(R.id.action_sort_name)?.isChecked = true
        } else {
            menu.findItem(R.id.action_sort_date)?.isChecked = true
        }
        menu.findItem(R.id.action_only_not_watched)?.let { updateFilterIcon(it) }
        return true
    }

    private fun updateFilterIcon(item: MenuItem) {
        if (isOnlyNotWatched()) {
            item.setIcon(R.drawable.ic_hide_watched)
        } else {
            item.setIcon(R.drawable.ic_show_all)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_stats -> {
                startActivity(Intent(this, StatsActivity::class.java))
            }
            R.id.action_sort_date -> {
                item.isChecked = true
                saveSetting(KEY_SORT_BY_NAME, false)
                loadMatches()
            }
            R.id.action_sort_name -> {
                item.isChecked = true
                saveSetting(KEY_SORT_BY_NAME, true)
                loadMatches()
            }
            R.id.action_only_not_watched -> {
                val onlyNotWatched = !isOnlyNotWatched()
                saveSetting(KEY_ONLY_NOT_WATCHED, onlyNotWatched)
                updateFilterIcon(item)

                if (onlyNotWatched) {
                    Toast.makeText(this, getString(R.string.filter_on), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, getString(R.string.filter_off), Toast.LENGTH_SHORT).show()
                }
                loadMatches()
            }
            R.id.action_delete_all -> {
                showDeleteAllDialog()
            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun showDeleteAllDialog() {
        AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_all_title))
                .setMessage(getString(R.string.delete_all_question))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    Thread {
                        AppDatabase.getInstance(this).matchDao().deleteAll()
                        runOnUiThread {
                            adapter.clearAll()
                        }
                    }.start()
                }
                .setNegativeButton(getString(R.string.no), null)
                .show()
    }

    fun showEditMatchDialog(matchToEdit: FootballMatch) {
        val editDialog = MatchDialog()

        val bundle = Bundle()
        bundle.putSerializable(KEY_MATCH_TO_EDIT, matchToEdit)
        editDialog.arguments = bundle

        editDialog.show(supportFragmentManager, "TAG_MATCH_EDIT")
    }

    fun showDetails(match: FootballMatch) {
        val intent = Intent(this, DetailsActivity::class.java)
        intent.putExtra(KEY_MATCH_DETAILS, match)
        startActivity(intent)
    }

    fun showUndoSnackbar(match: FootballMatch, position: Int) {
        Snackbar.make(recyclerMatches, getString(R.string.match_deleted, match.name), Snackbar.LENGTH_LONG)
                .setAction(getString(R.string.undo)) {
                    Thread {
                        AppDatabase.getInstance(this).matchDao().insertMatch(match)
                        runOnUiThread {
                            adapter.addMatchAt(match, position)
                        }
                    }.start()
                }
                .show()
    }

    override fun matchCreated(match: FootballMatch) {
        Thread {
            AppDatabase.getInstance(this@MainActivity).matchDao().insertMatch(match)

            runOnUiThread {
                loadMatches()
            }
        }.start()
    }

    override fun matchUpdated(match: FootballMatch) {
        Thread {
            AppDatabase.getInstance(this@MainActivity).matchDao().updateMatch(match)

            runOnUiThread {
                adapter.updateMatch(match)
            }
        }.start()
    }
}
