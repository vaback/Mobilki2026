package com.example.pokemonevolution

import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.roundToInt

@Composable
fun EvolutionScreen(
    state: EvolutionUiState,
    onOpenPokemon: (String) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Назад")
        }

        Text(
            text = "Цепочка эволюции",
            style = MaterialTheme.typography.headlineSmall
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                EvolutionUiState.Loading -> CircularProgressIndicator()

                is EvolutionUiState.Ready -> {
                    if (state.steps.isEmpty()) {
                        Text("Цепочка эволюции пуста")
                    } else {
                        EvolutionList(
                            steps = state.steps,
                            onOpenPokemon = onOpenPokemon
                        )
                    }
                }

                is EvolutionUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onRetry) {
                            Text("Повторить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvolutionList(
    steps: List<EvolutionStep>,
    onOpenPokemon: (String) -> Unit
) {
    val latestOnOpenPokemon = rememberUpdatedState(onOpenPokemon)
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()

    val rows = remember(steps) {
        val depthByName = mutableMapOf<String, Int>()

        steps.map { step ->
            val depth = depthByName[step.name] ?: 0

            step.evolvesTo.forEach { childName ->
                depthByName[childName] = depth + 1
            }

            EvolutionRow(name = step.name, depth = depth)
        }
    }

    val evolutionAdapter = remember(textColor) {
        EvolutionAdapter(textColor) { name ->
            latestOnOpenPokemon.value(name)
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            RecyclerView(context).apply {
                layoutManager = LinearLayoutManager(context)
                adapter = evolutionAdapter
            }
        },
        update = { recyclerView ->
            if (recyclerView.adapter !== evolutionAdapter) {
                recyclerView.adapter = evolutionAdapter
            }
            evolutionAdapter.submitList(rows)
        }
    )
}

private data class EvolutionRow(
    val name: String,
    val depth: Int
)

private class EvolutionAdapter(
    private val textColor: Int,
    private val onOpenPokemon: (String) -> Unit
) : ListAdapter<EvolutionRow, EvolutionAdapter.Holder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val label = TextView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            minimumHeight = dp(52)
            gravity = Gravity.CENTER_VERTICAL
            textSize = 18f
            setTextColor(this@EvolutionAdapter.textColor)
            isFocusable = true

            val backgroundValue = TypedValue()
            if (context.theme.resolveAttribute(
                    android.R.attr.selectableItemBackground,
                    backgroundValue,
                    true
                )
            ) {
                setBackgroundResource(backgroundValue.resourceId)
            }
        }

        return Holder(label)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val row = getItem(position)

        holder.label.apply {
            text = if (row.depth == 0) row.name else "↳ ${row.name}"
            setPaddingRelative(dp(8 + 24 * row.depth), dp(8), dp(8), dp(8))
            setOnClickListener { onOpenPokemon(row.name) }
        }
    }

    class Holder(val label: TextView) : RecyclerView.ViewHolder(label)

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<EvolutionRow>() {
            override fun areItemsTheSame(old: EvolutionRow, new: EvolutionRow): Boolean {
                return old.name == new.name
            }

            override fun areContentsTheSame(old: EvolutionRow, new: EvolutionRow): Boolean {
                return old == new
            }
        }
    }
}

private fun View.dp(value: Int): Int {
    return (value * resources.displayMetrics.density).roundToInt()
}