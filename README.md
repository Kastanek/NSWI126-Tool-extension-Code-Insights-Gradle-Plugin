# Code Insights gradle plugin
- `.jar` soubor se dvěma pluginy pro gradle umožňující uživateli pomocí gradle tasků zobrazit statistiky ohledně počtu řádků a velikostí jednotlivých souborů
- obsahuje dva spustitelné tasky
  - `gradle linesInsights`
  - `gradle sizeInsights`
## Tvorba pluginu
- projekt [gradle_plugins](./gradle_plugins) obsahuje kód pro vytvoření pluginu v následujících dvou packages:
  - [filesize](./gradle_plugins/src/main/java/cz/cuni/mff/gradleplugin/filesize/) – zdrojové kódy pro sizeInsights plugin
  - [linecount](./gradle_plugins/src/main/java/cz/cuni/mff/gradleplugin/linecount/) – zdrojové kódy pro linesInsights plugin
- spuštěním příkazu `gradle build` z adresáře [gradle_plugins](./gradle_plugins/) dojde k vytvoření [code_insights.jar](./code_insights.jar) obsahující oba funkční pluginy připravené k použití
## Použití
- projekt [applyplugin](./applyplugin/) obsahuje ukázkové použití pluginů, důležitý je adresář [libs](./applyplugin/libs/) a [build.gradle](./applyplugin/build.gradle)
- pro účely předmětu není plugin publikován v [Gradle Plugin Portal](https://plugins.gradle.org/), je tedy nutné nejprve [plugin stáhnout](./code_insights.jar) a přidat do projektu, doporučuji vytvořit v kořenovém adresáři projetku adresář `libs` a do něj stažený `.jar` přidat
- nyní je třeba upravit `build.gradle`(Groovy) přidáním následujících konfiguračních fragmentů
```groovy
buildscript {
    dependencies {
        classpath files('libs/code_insights.jar')
    }
}
plugins {
    id 'java'
}
apply plugin: 'cz.cuni.mff.gradleplugin.sizeinsights'
apply plugin: 'cz.cuni.mff.gradleplugin.linesinsights'

sizeInsightsConfig {
    extensions = [] // File extensions without the dot eg. 'java', 'json'
    dir = 'src'
    outputFormat = 'pretty' // Options: 'simple' or 'pretty'
}

linesInsightsConfig {
    extensions = []  // File extensions without the dot eg. 'java', 'json'
    ignoreEmpty = true
    outputFormat = 'pretty' // Options: 'simple' or 'pretty'
    dir = 'src'
}
```
- nyní stačí z kořene projektu spustit konkrétní plugin pomocí odpovídajícího tasku
- `gradle sizeInsights` / `gradle linesInsights`
  
### Konfigurace
- jak lze vidět na předchozím fragmentu, oba pluginy poskytují několik konfiguračních možností
#### extensions
- list koncovek souborů, pro které chceme plugin aplikovat, default všechny
- příklad `extensions = [java, kt, json]`
#### dir
- zdrojový adresář pro rekurzivní aplikaci pluginu pro adresář samotný a všechny jeho podadresáře
- zpravidla adresář `src`, default kořenový adresář
#### outputFormat
- možnosti
  - simple - default, vypíše soubory pouze pod sebe s příslušnou hodnotou
  - pretty - vypíše soubory včetně adresářu ve stromovité struktuře
#### ignoreEmpty
- pouze pro lineCount plugin
- možnosti:
  - true - ignoruje prázdné řádky v souboru
  - false - default, započítává do výsledku i prázdné řádky

### Ukázkový výstup
![output](./gradleplug.PNG)
