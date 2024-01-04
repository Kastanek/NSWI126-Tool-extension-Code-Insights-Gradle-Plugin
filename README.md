# Code Insights gradle plugin
- plugin pro gradle umožňující uživateli zobrazit statistiky ohledně počtu řádků a velikostí jednotlivých souborů

## Tvorba pluginu
- projekt []()
## Použití
- pro účely předmětu není plugin publikován v [Gradle Plugin Portal](https://plugins.gradle.org/), je tedy nutné přidat .jar soubor do projektu, v tomto případě doporučuji vytvořit v rkořenovém adresáři projetku adresář `libs` a do něj .jar přidat
- nyní je třeba upravit `build.gradle`(Groovy) přidáním následujících konfiguračních fragmentů
```groovy
buildscript {
    dependencies {
        classpath  files('libs/gradle_plugins-1.0.jar')
    }
}
plugins {
    id 'java'
}
apply plugin: 'cz.cuni.mff.gradleplugin.filesize'
apply plugin: 'cz.cuni.mff.gradleplugin.linecount'

fileSizeConfig {
    extensions = [] // specify the desired file extensions
    dir="src"
    outputFormat="pretty"
}

lineCountConfig {
    extensions = []
    ignoreEmpty = true
    outputFormat = 'pretty' // Options: 'simple' or 'pretty'
    dir='src'
}
```

