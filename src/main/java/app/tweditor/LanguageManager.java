package app.tweditor;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class LanguageManager
{
  private static final String DEFAULT_LANGUAGE = "Chinese";
  private static LanguageManager instance;
  private Map<String, Map<String, String>> languageMap;
  private String currentLanguage;

  private LanguageManager()
  {
    this.languageMap = new HashMap<>();
    this.currentLanguage = DEFAULT_LANGUAGE;
  }

  public static synchronized LanguageManager getInstance()
  {
    if (instance == null) {
      instance = new LanguageManager();
    }
    return instance;
  }

  public boolean loadLanguages()
  {
    InputStream inputStream = LanguageManager.class.getClassLoader().getResourceAsStream("language.ini");
    if (inputStream == null) {
      return false;
    }

    try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"))) {
      String line;
      String currentSection = null;
      Map<String, String> currentMap = null;

      while ((line = reader.readLine()) != null) {
        line = line.trim();

        if (line.isEmpty() || line.startsWith(";")) {
          continue;
        }

        if (line.startsWith("[") && line.endsWith("]")) {
          if (currentSection != null && currentMap != null) {
            languageMap.put(currentSection, currentMap);
          }

          currentSection = line.substring(1, line.length() - 1).trim();
          currentMap = new HashMap<>();
        } else if (currentSection != null && currentMap != null) {
          int equalsIndex = line.indexOf('=');
          if (equalsIndex > 0) {
            String key = line.substring(0, equalsIndex).trim();
            String value = line.substring(equalsIndex + 1).trim();
            currentMap.put(key, value);
          }
        }
      }

      if (currentSection != null && currentMap != null) {
        languageMap.put(currentSection, currentMap);
      }

      return true;
    } catch (IOException e) {
      return false;
    }
  }

  public void setCurrentLanguage(String language)
  {
    if (languageMap.containsKey(language)) {
      this.currentLanguage = language;
    }
  }

  public String getCurrentLanguage()
  {
    return currentLanguage;
  }

  public String getString(String key)
  {
    return getString(key, key);
  }

  public String getString(String key, String defaultValue)
  {
    Map<String, String> langMap = languageMap.get(currentLanguage);
    if (langMap != null && langMap.containsKey(key)) {
      return langMap.get(key);
    }

    Map<String, String> defaultMap = languageMap.get(DEFAULT_LANGUAGE);
    if (defaultMap != null && defaultMap.containsKey(key)) {
      return defaultMap.get(key);
    }

    return defaultValue;
  }

  public String[] getAvailableLanguages()
  {
    return languageMap.keySet().toArray(new String[0]);
  }

  public boolean hasLanguage(String language)
  {
    return languageMap.containsKey(language);
  }
}
