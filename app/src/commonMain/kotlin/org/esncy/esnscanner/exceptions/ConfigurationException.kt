package org.esncy.esnscanner.exceptions

class ConfigurationException(
    val configTitles: List<String>
) : Exception() {
    override val message: String
        get() = "Configuration Error: Please check the " + configTitles.joinToString(", ")
}