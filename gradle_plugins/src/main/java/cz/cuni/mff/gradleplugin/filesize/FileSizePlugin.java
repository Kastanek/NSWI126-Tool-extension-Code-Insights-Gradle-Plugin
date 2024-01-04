package cz.cuni.mff.gradleplugin.filesize;

import org.gradle.api.DefaultTask;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.TaskAction;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * Files size plugin implementation
 */
public class FileSizePlugin implements Plugin<Project> {
    /**
     * Defines plugin behaviour
     * @param project Project the plugin is applied to
     */
    @Override
    public void apply(Project project) {
        project.getExtensions().create("fileSizeConfig", FileSizeExtension.class);

        project.getTasks().create("calculateFileSize", FileSizeTask.class);
    }

    public static class FileSizeTask extends DefaultTask {
        private static final String[] COLORS = {"\u001B[31m", "\u001B[32m", "\u001B[33m", "\u001B[34m", "\u001B[35m", "\u001B[36m"};
        private static final String RESET_COLOR = "\u001B[0m";
        private static final String ORANGE_COLOR = "\u001B[38;5;208m";
        private static final String GRAY="\u001B[37m";

        @TaskAction
        public void calculateFileSize() {
            FileSizeExtension extension = getProject().getExtensions().findByType(FileSizeExtension.class);
            List<String> extensions = extension != null ? extension.getExtensions() : null;
            String outputFormat = extension != null ? extension.getOutputFormat() : "simple";
            String dir = extension != null && extension.getDir() != null ? extension.getDir() : ".";

            Path startPath = Paths.get(getProject().getProjectDir().toString(), dir);
            Map<Path, Long> fileSizes = new HashMap<>();
            AtomicLong totalSize = new AtomicLong();

            try (Stream<Path> paths = Files.walk(startPath)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> extensions == null ||  extension.getExtensions().isEmpty() || extensions.stream().anyMatch(ext -> path.toString().endsWith(ext)))
                        .forEach(path -> {
                            long fileSize = path.toFile().length();
                            fileSizes.put(path, fileSize);
                            totalSize.addAndGet(fileSize);
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }

            if ("pretty".equals(outputFormat)) {
                printPretty(startPath, fileSizes);
            } else {

                fileSizes.forEach((path, size) -> System.out.println(path + ": " + size + " bytes"));
            }
            System.out.println();
            System.out.println(ORANGE_COLOR + "Total File Size: " + totalSize.get() + " bytes" + RESET_COLOR);
        }

        private void printPretty(Path startPath, Map<Path, Long> fileSizes) {
            Map<Path, Long> directorySizes = new HashMap<>();
            fileSizes.forEach((file, size) -> {
                Path parent = startPath.relativize(file).getParent();
                while (parent != null) {
                    directorySizes.put(parent, directorySizes.getOrDefault(parent, 0L) + size);
                    parent = parent.getParent();
                }
            });


            printDirectory(startPath, startPath, 0, directorySizes, fileSizes);
        }

        private void printDirectory(Path basePath, Path currentPath, int depth,
                                    Map<Path, Long> directorySizes, Map<Path, Long> fileSizes) {
            Path relativePath = basePath.relativize(currentPath);

            if (!relativePath.toString().isEmpty() && directorySizes.getOrDefault(relativePath, 0L) > 0) {
                String color = depth < COLORS.length ? COLORS[depth] : COLORS[depth % COLORS.length];
                System.out.println(indent(depth) + color + relativePath.getFileName() + RESET_COLOR + GRAY + " (" + directorySizes.get(relativePath) + ")" + RESET_COLOR);
            }

            try (Stream<Path> stream = Files.list(currentPath)) {
                stream.forEach(path -> {
                    if (Files.isDirectory(path)) {
                        printDirectory(basePath, path, depth + 1, directorySizes, fileSizes);
                    } else if (fileSizes.containsKey(path)) {
                        String color = (depth + 1) < COLORS.length ? COLORS[depth + 1] : COLORS[(depth + 1) % COLORS.length];
                        System.out.println(indent(depth + 1) + color + path.getFileName() + " - " + RESET_COLOR + ORANGE_COLOR + fileSizes.get(path) + " bytes" + RESET_COLOR);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private String indent(int depth) {
            return " ".repeat(depth * 2);
        }
    }
}
