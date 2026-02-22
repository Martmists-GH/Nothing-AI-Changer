import org.gradle.api.*
import org.gradle.api.tasks.*
import org.gradle.kotlin.dsl.*
import java.net.URI


abstract class DownloadTask : DefaultTask() {
    @Input
    val sourceUrl = project.objects.property<String>()

    @Input
    val fileName = project.objects.property<String>().convention(sourceUrl.map { it.split('/').last() })

    @Internal
    val outputDir = project.objects.directoryProperty().convention(project.layout.buildDirectory.dir("downloads"))

    @OutputFile
    val outFile = project.objects.fileProperty().convention(outputDir.file(fileName))

    @TaskAction
    fun run() {
        URI(sourceUrl.get()).toURL().openStream().use { input ->
            val outFile = outputDir.file(fileName).get().asFile
            if (!outFile.exists()) {
                outFile.parentFile.mkdirs()
                outFile.createNewFile()
            }
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
