package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.chemistry.ChemistryGlossaryData
import com.example.domain.model.GlossaryCategory
import com.example.domain.model.GlossaryTerm
import com.example.ui.theme.LocalMinesweeperPalette
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchableGlossaryComponent(
  modifier: Modifier = Modifier,
  initialQuery: String = "",
  terms: List<GlossaryTerm> = ChemistryGlossaryData.terms,
) {
  val palette = LocalMinesweeperPalette.current
  var query by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
  var selectedCategory by rememberSaveable { mutableStateOf(GlossaryCategory.ALL) }
  var expandedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

  val filteredTerms =
    remember(query, selectedCategory, terms) {
      if (terms === ChemistryGlossaryData.terms) {
        ChemistryGlossaryData.search(query, selectedCategory)
      } else {
        val catList =
          if (selectedCategory == GlossaryCategory.ALL) terms
          else terms.filter { it.category == selectedCategory }
        val norm = ChemistryGlossaryData.normalizeForSearch(query)
        if (norm.isEmpty()) catList
        else
          catList.filter { item ->
            val hay =
              ChemistryGlossaryData.normalizeForSearch(
                "${item.term} ${item.symbolOrFormula.orEmpty()} ${item.definition} ${item.chemicalContext} ${item.example} ${item.relatedTopics.joinToString(" ")} ${item.keywords.joinToString(" ")}"
              )
            norm.split(" ").filter { it.isNotBlank() }.all { it in hay }
          }
      }
    }

  val quickQueries = listOf("Mol", "pH", "H₂SO₄", "Oxi hóa - khử", "Este", "Nhận biết")

  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedTextField(
      value = query,
      onValueChange = { query = it },
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("glossary_search_input"),
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      placeholder = {
        Text(
          text = "Tìm thuật ngữ, công thức (vd: mol, H2SO4, este)...",
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = "Tìm kiếm thuật ngữ",
          tint = palette.accentCyan,
        )
      },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(
            onClick = { query = "" },
            modifier = Modifier.size(48.dp).testTag("glossary_clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Xóa từ khóa",
            )
          }
        }
      },
    )

    // Category filter chips
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      GlossaryCategory.entries.forEach { category ->
        FilterChip(
          selected = selectedCategory == category,
          onClick = { selectedCategory = category },
          modifier = Modifier.height(40.dp).testTag("glossary_cat_${category.name}"),
          label = { Text(text = category.displayName, maxLines = 1) },
        )
      }
    }

    // Quick suggestion pills when search bar is empty
    if (query.isBlank()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Gợi ý:",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        quickQueries.forEach { suggestion ->
          AssistChip(
            onClick = { query = suggestion },
            label = { Text(text = suggestion, style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("glossary_suggestion_$suggestion"),
          )
        }
      }
    }

    // Count bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Hiển thị ${filteredTerms.size}/${terms.size} thuật ngữ",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag("glossary_result_count"),
      )
      if (query.isNotBlank() || selectedCategory != GlossaryCategory.ALL) {
        Text(
          text = "Nhấn thẻ để xem ngữ cảnh",
          style = MaterialTheme.typography.labelSmall,
          color = palette.accentCyan,
        )
      }
    }

    if (filteredTerms.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp),
        contentAlignment = Alignment.TopCenter,
      ) {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, palette.subtleBorder, RoundedCornerShape(20.dp)),
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(20.dp),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoStories,
              contentDescription = null,
              tint = palette.accentCyan,
              modifier = Modifier.size(44.dp),
            )
            Text(
              text = "Không tìm thấy thuật ngữ phù hợp",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Thử tìm không dấu (vd: 'nong do', 'este', 'H2SO4') hoặc chuyển về Tất cả chuyên mục.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
              onClick = {
                query = ""
                selectedCategory = GlossaryCategory.ALL
              },
              modifier = Modifier.testTag("glossary_reset_filters_button"),
            ) {
              Text(text = "Xóa bộ lọc")
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filteredTerms, key = { it.id }) { item ->
          val isExpanded =
            item.id in expandedIds || (query.isNotBlank() && filteredTerms.size <= 2)
          val accent = categoryAccentColor(item.category)
          GlossaryTermCard(
            item = item,
            accent = accent,
            expanded = isExpanded,
            onToggleExpand = {
              expandedIds =
                if (item.id in expandedIds) expandedIds - item.id
                else expandedIds + item.id
            },
            onTopicClick = { topic -> query = topic },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlossaryTermCard(
  item: GlossaryTerm,
  accent: Color,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onTopicClick: (String) -> Unit,
) {
  val palette = LocalMinesweeperPalette.current
  val interaction = rememberInteractionSource()

  Surface(
    onClick = onToggleExpand,
    interactionSource = interaction,
    modifier =
      Modifier.fillMaxWidth()
        .then(rememberPressScaleModifier(interaction))
        .border(
          width = if (expanded) 1.5.dp else 1.dp,
          color = if (expanded) accent.copy(alpha = 0.7f) else palette.subtleBorder,
          shape = RoundedCornerShape(18.dp),
        )
        .testTag("glossary_term_${item.id}"),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = accent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(34.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = item.term,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = item.category.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "• ${item.gradeRange}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "Thu gọn" else "Mở rộng chi tiết",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }

      if (!item.symbolOrFormula.isNullOrBlank()) {
        Surface(
          color = accent.copy(alpha = 0.11f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = item.symbolOrFormula,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      Text(
        text = item.definition,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(1.dp)
                .background(palette.subtleBorder)
          )

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Ngữ cảnh Hóa học & Đề thi",
              style = MaterialTheme.typography.labelLarge,
              color = palette.accentCyan,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = item.chemicalContext,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = palette.warningColor,
                modifier = Modifier.size(18.dp),
              )
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "Ví dụ minh họa",
                  style = MaterialTheme.typography.labelMedium,
                  color = palette.warningColor,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = item.example,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          if (item.relatedTopics.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              item.relatedTopics.forEach { topic ->
                Surface(
                  onClick = { onTopicClick(topic) },
                  color = palette.accentCyan.copy(alpha = 0.12f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = "# $topic",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun categoryAccentColor(category: GlossaryCategory): Color {
  val palette = LocalMinesweeperPalette.current
  return when (category) {
    GlossaryCategory.ALL -> palette.accentCyan
    GlossaryCategory.FOUNDATION_THCS -> palette.victoryColor
    GlossaryCategory.GENERAL_CHEMISTRY -> palette.accentCyan
    GlossaryCategory.INORGANIC -> palette.flagColor
    GlossaryCategory.ORGANIC -> palette.warningColor
    GlossaryCategory.CALCULATION_LAB -> palette.victoryColor
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossaryBottomSheet(
  initialQuery: String = "",
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.background,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().fillMaxHeight(0.86f),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = null,
            tint = LocalMinesweeperPalette.current.accentCyan,
          )
          Text(
            text = "Từ điển Hóa học",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp).testTag("glossary_sheet_close_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Close, contentDescription = "Đóng từ điển")
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
      SearchableGlossaryComponent(
        initialQuery = initialQuery,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
