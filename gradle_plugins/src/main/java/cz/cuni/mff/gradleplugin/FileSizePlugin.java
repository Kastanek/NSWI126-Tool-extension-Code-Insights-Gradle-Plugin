package cz.cuni.mff.gradleplugin;

import org.gradle.api.DefaultTask;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.ConfigurableFileTree;
import org.gradle.api.file.FileTree;
import org.gradle.api.tasks.TaskAction;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class FileSizePlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        // Register the extension
        project.getExtensions().create("fileSizeConfig", FileSizeExtension.class);

        // Create the task
        project.getTasks().create("calculateFileSize", FileSizeTask.class);
    }

    public static class FileSizeTask extends org.gradle.api.DefaultTask {
        @TaskAction
        public void calculateSizes() {
            FileSizeExtension extension = getProject().getExtensions().findByType(FileSizeExtension.class);
            List<String> extensions = extension != null ? extension.getExtensions() : Collections.emptyList();

            Path srcPath = Paths.get(getProject().getProjectDir().toString(), "src");
            try (Stream<Path> paths = Files.walk(srcPath)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> extensions.isEmpty() || extensions.stream().anyMatch(ext -> path.toString().endsWith(ext)))
                        .forEach(path -> {
                            File file = path.toFile();
                            long size = file.length();
                            System.out.println(file + ": " + size + " bytes");
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
