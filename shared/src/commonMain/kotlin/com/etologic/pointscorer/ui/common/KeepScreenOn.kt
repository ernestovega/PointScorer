package com.etologic.pointscorer.ui.common

import androidx.compose.runtime.Composable

/** Keeps the screen awake while this is in the composition (used during a game). */
@Composable
expect fun KeepScreenOn()
