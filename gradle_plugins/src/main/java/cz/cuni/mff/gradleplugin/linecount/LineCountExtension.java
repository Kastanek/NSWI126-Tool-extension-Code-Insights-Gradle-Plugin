package cz.cuni.mff.gradleplugin.linecount;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains configuration properties for linesInsights task
 */
public class LineCountExtension {
    private List<String> extensions = new ArrayList<>();
    private String dir = ".";
    private boolean ignoreEmpty = false;
    private String outputFormat = "simple";

    public List<String> getExtensions() {
        return extensions;
    }

    public boolean isIgnoreEmpty() {
        return ignoreEmpty;
    }

    public String getOutputFormat() {
        return outputFormat;
    }

    public void setExtensions(List<String> extensions) {
        this.extensions = extensions;
    }

    public void setIgnoreEmpty(boolean ignoreEmpty) {
        this.ignoreEmpty = ignoreEmpty;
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
