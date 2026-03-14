package com.icdominguez.addressform.presentation.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

@Composable
fun CustomDropDownMenu(
    modifier: Modifier = Modifier,
    query: String,
    label: String,
    isDropDownListVisible: Boolean = false,
    items: List<String> = emptyList(),
    isEnabled: Boolean = false,
    isLoading: Boolean = false,
    maxLines: Int = 1,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onQueryChange: (String) -> Unit,
    onClearQueryClicked: () -> Unit,
    onDropDownItemClicked: (String) -> Unit,
) {
    var textFieldValue by remember(query) {
        mutableStateOf(TextFieldValue(text = query, selection = TextRange(query.length)))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            modifier = modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            value = textFieldValue,
            label = {
                Text(text = label)
            },
            onValueChange = { newValue ->
                textFieldValue = newValue
                onQueryChange(newValue.text)
            },
            trailingIcon = {
                if (query.isNotEmpty() && query.length >= 3) {
                    IconButton(
                        onClick = { onClearQueryClicked() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close button"
                        )
                    }
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp),
                        strokeWidth = 2.dp,
                    )
                }

            },
            maxLines = maxLines,
            enabled = isEnabled,
        )

        AnimatedVisibility(visible = isDropDownListVisible) {
            Surface(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(max = 200.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp)),
                tonalElevation = 2.dp,
            ) {
                LazyColumn {
                    items(items) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    onClick = { onDropDownItemClicked(item) }
                                )
                                .padding(all = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item)
                        }
                    }
                }
            }
        }
    }
}