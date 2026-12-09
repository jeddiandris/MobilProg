package hu.android.foci.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import hu.android.foci.MainActivity
import hu.android.foci.R
import hu.android.foci.data.AppDatabase
import hu.android.foci.data.FootballMatch
import hu.android.foci.touch.MatchTouchHelperAdapter
import kotlinx.android.synthetic.main.row_match.view.*
import java.util.*

class MatchAdapter(private val activity: MainActivity, matches: List<FootballMatch>)
    : RecyclerView.Adapter<MatchAdapter.ViewHolder>(), MatchTouchHelperAdapter {

    private val matches = mutableListOf<FootballMatch>()

    init {
        this.matches.addAll(matches)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
                R.layout.row_match, parent, false
        )
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return matches.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val match = matches[position]

        holder.tvName.text = match.name
        holder.tvStadiumDate.text = activity.getString(R.string.stadium_date, match.stadium, match.date)
        if (match.winner.isEmpty()) {
            holder.tvWinner.text = activity.getString(R.string.no_winner_yet)
        } else {
            holder.tvWinner.text = activity.getString(R.string.winner_text, match.winner)
        }
        holder.cbWatched.isChecked = match.watched

        holder.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                deleteMatch(pos)
            }
        }

        holder.btnEdit.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                activity.showEditMatchDialog(matches[pos])
            }
        }

        holder.itemView.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                activity.showDetails(matches[pos])
            }
        }

        holder.cbWatched.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                val clickedMatch = matches[pos]
                clickedMatch.watched = holder.cbWatched.isChecked
                Thread {
                    AppDatabase.getInstance(activity).matchDao().updateMatch(clickedMatch)
                }.start()
            }
        }
    }

    fun addMatch(match: FootballMatch) {
        matches.add(match)
        notifyItemInserted(matches.lastIndex)
    }

    fun addMatchAt(match: FootballMatch, position: Int) {
        val pos = if (position > matches.size) matches.size else position
        matches.add(pos, match)
        notifyItemInserted(pos)
    }

    fun deleteMatch(position: Int) {
        if (position < 0 || position >= matches.size) return

        val match = matches[position]
        matches.removeAt(position)
        notifyItemRemoved(position)

        Thread {
            AppDatabase.getInstance(activity).matchDao().deleteMatch(match)
        }.start()

        activity.showUndoSnackbar(match, position)
    }

    fun updateMatch(match: FootballMatch) {
        val idx = matches.indexOfFirst { it.matchId == match.matchId }
        if (idx != -1) {
            matches[idx] = match
            notifyItemChanged(idx)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setMatches(newMatches: List<FootballMatch>) {
        matches.clear()
        matches.addAll(newMatches)
        notifyDataSetChanged()
    }

    fun clearAll() {
        val count = matches.size
        matches.clear()
        notifyItemRangeRemoved(0, count)
    }

    override fun onItemDismissed(position: Int) {
        deleteMatch(position)
    }

    override fun onItemMoved(fromPosition: Int, toPosition: Int) {
        Collections.swap(matches, fromPosition, toPosition)
        notifyItemMoved(fromPosition, toPosition)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.tvName
        val tvStadiumDate: TextView = itemView.tvStadiumDate
        val tvWinner: TextView = itemView.tvWinner
        val cbWatched: CheckBox = itemView.cbWatched
        val btnDelete: Button = itemView.btnDelete
        val btnEdit: Button = itemView.btnEdit
    }
}
