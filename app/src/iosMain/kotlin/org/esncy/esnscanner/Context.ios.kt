package org.esncy.esnscanner

import androidx.compose.runtime.Composable
import coil3.PlatformContext

@Composable
actual fun getPlatformContext(): Any? = PlatformContext.INSTANCE