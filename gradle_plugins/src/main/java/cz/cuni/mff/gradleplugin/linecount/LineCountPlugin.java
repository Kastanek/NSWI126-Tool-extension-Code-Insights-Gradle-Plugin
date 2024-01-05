package cz.cuni.mff.gradleplugin.linecount;

import org.gradle.api.DefaultTask;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.tasks.TaskAction;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/**
 * Defines plugin for counting lines in files
 */
public class LineCountPlugin implements Plugin<Project> {
    @Override
    public void apply(Project project) {
        project.getExtensions().create("linesInsightsConfig", LineCountExtension.class);

        project.getTasks().create("linesInsights", LineCountTask.class);
    }

    public static class LineCountTask extends DefaultTask {
        private static final String[] COLORS = {"\u001B[31m", "\u001B[32m", "\u001B[33m", "\u001B[34m", "\u001B[35m", "\u001B[36m"};
        private static final String RESET_COLOR = "\u001B[0m";
        private static final String ORANGE_COLOR = "\u001B[38;5;208m";
        private static final String GREY_COLOR = "\u001B[37m";

        @TaskAction
        public void countLines() {
            LineCountExtension extension = getProject().getExtensions().findByType(LineCountExtension.class);
            List<String> extensions = extension != null ? extension.getExtensions() : null;
            boolean ignoreEmpty = extension != null && extension.isIgnoreEmpty();
            String outputFormat = extension != null ? extension.getOutputFormat() : "simple";
            String dir = extensions != null ? extension.getDir() : ".";

            Path startPath = Paths.get(getProject().getProjectDir().toString(), dir);
            Map<Path, Long> lineCounts = new HashMap<>();
            AtomicLong totalCount = new AtomicLong();

            try (Stream<Path> paths = Files.walk(startPath)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> extensions == null || extension.getExtensions().isEmpty() || extensions.stream().anyMatch(ext -> path.toString().endsWith("." + ext)))
                        .forEach(path -> {
                            long lineCount = countFileLines(path.toFile(), ignoreEmpty);
                            lineCounts.put(path, lineCount);
                            totalCount.addAndGet(lineCount);
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }

            if ("pretty".equals(outputFormat)) {
                printPretty(startPath, lineCounts);
            } else {

                lineCounts.forEach((path, count) -> System.out.println(path + ": " + count + " lines"));
            }
            System.out.println();
            System.out.println(ORANGE_COLOR + "Total Line Count: " + totalCount + RESET_COLOR);
        }


        private void printPretty(Path startPath, Map<Path, Long> lineCounts) {

            Map<Path, Long> directoryCounts = new HashMap<>();
            lineCounts.forEach((file, count) -> {
                Path parent = startPath.relativize(file).getParent();
                while (parent != null) {
                    directoryCounts.put(parent, directoryCounts.getOrDefault(parent, 0L) + count);
                    parent = parent.getParent();
                }
            });


            printDirectory(startPath, startPath, 0, directoryCounts, lineCounts);
        }

        private void printDirectory(Path basePath, Path currentPath, int depth,
                                    Map<Path, Long> directoryCounts, Map<Path, Long> lineCounts) {
            Path relativePath = basePath.relativize(currentPath);


            if (!relativePath.toString().isEmpty() && directoryCounts.getOrDefault(relativePath, 0L) > 0) {
                String color = depth < COLORS.length ? COLORS[depth] : COLORS[depth % COLORS.length];
                System.out.println(indent(depth) + color + relativePath.getFileName() + RESET_COLOR + GREY_COLOR + " (" + directoryCounts.get(relativePath) + ")" + RESET_COLOR);
            }

            try (Stream<Path> stream = Files.list(currentPath)) {
                stream.forEach(path -> {
                    if (Files.isDirectory(path)) {
                        printDirectory(basePath, path, depth + 1, directoryCounts, lineCounts);
                    } else if (lineCounts.containsKey(path)) {
                        String color = (depth + 1) < COLORS.length ? COLORS[depth + 1] : COLORS[(depth + 1) % COLORS.length];
                        System.out.println(indent(depth + 1) + color + path.getFileName() + " - " + RESET_COLOR + ORANGE_COLOR + lineCounts.get(path) + " lines" + RESET_COLOR);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private String indent(int depth) {
            return " ".repeat(depth * 2);
        }

        private long countFileLines(File file, boolean ignoreEmpty) {
            try (Stream<String> stream = Files.lines(file.toPath())) {
                return ignoreEmpty ? stream.filter(line -> !line.trim().isEmpty()).count() : stream.count();
            } catch (Exception e) {
                e.printStackTrace();
                return 0;
            }
        }
    }
}

