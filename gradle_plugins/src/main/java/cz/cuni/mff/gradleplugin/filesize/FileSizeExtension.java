package cz.cuni.mff.gradleplugin.filesize;

import org.gradle.api.Project;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains configuration properties for sizeInsights task
 */
public class FileSizeExtension {
    private List<String> extensions = new ArrayList<>();
    private String dir = ".";
    private String outputFormat = "simple";

    public List<String> getExtensions() {
        return extensions;
    }

    public String getOutputFormat() {
        return outputFormat;
    }

    public void setExtensions(List<String> extensions) {
        this.extensions = extensions;
    }

    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }
}
