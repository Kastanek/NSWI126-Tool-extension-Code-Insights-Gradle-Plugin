package cz.cuni.mff.gradleplugin;

import org.gradle.api.Project;

import java.util.ArrayList;
import java.util.List;

public class FileSizeExtension {
    private List<String> extensions = new ArrayList<>();

    public List<String> getExtensions() {
        return extensions;
    }

    public void setExtensions(List<String> extensions) {
        this.extensions = extensions;
    }
}
