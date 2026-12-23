package al.bruno.weather.buildlogic

import com.android.build.api.dsl.ApkSigningConfig
import org.gradle.api.Project
import java.util.Properties

/**
 * The keys in keystore.properties, which is not in Git. It holds storeFile, storePassword, keyAlias and
 * keyPassword for each key, as release.storeFile or debug.storeFile. Without them the release build is
 * unsigned, and debug uses Android's own debug key.
 */
internal class SigningKeys(private val rootProject: Project) {

    private val properties = Properties().apply {
        rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
    }

    fun read(name: String, into: ApkSigningConfig) {
        fun value(key: String) = properties.getProperty("$name.$key")?.takeIf { it.isNotBlank() }
        into.storeFile = rootProject.file(value("storeFile") ?: return)
        into.storePassword = value("storePassword")
        into.keyAlias = value("keyAlias")
        into.keyPassword = value("keyPassword")
    }
}
