package app.tweditor;

import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.text.Document;

public class StatsPanel extends JPanel
{
  private static final String[][] fieldKeys = { { "STATS_LEVEL", "STATS_VITALITY", "STATS_BRONZE_TALENTS" }, { "STATS_EXPERIENCE", "STATS_ENDURANCE", "STATS_SILVER_TALENTS" }, { "STATS_GOLD", "STATS_TOXICITY", "STATS_GOLD_TALENTS" } };
  private static final String[][] defaultNames = { { "Level", "Vitality", "Bronze Talents" }, { "Experience", "Endurance", "Silver Talents" }, { "Gold", "Toxicity", "Gold Talents" } };

  private static final String[][] databaseNames = { { "ExpLevel", "CurrentHitPoints", "TalentBronze" }, { "Experience", "CurrentEndurance", "TalentSilver" }, { "Gold", "CurrentToxicity", "TalentGold" } };
  private NumericField[][] statFields;

  private JLabel[][] labelFields;

  public StatsPanel()
  {
    super(new GridLayout(0, 3, 40, 0));
    DatabaseUpdateListener listener = new DatabaseUpdateListener();
    this.statFields = new NumericField[fieldKeys.length][3];
    this.labelFields = new JLabel[fieldKeys.length][3];
    LanguageManager lang = LanguageManager.getInstance();

    add(Box.createVerticalStrut(5));
    add(Box.createVerticalStrut(5));
    add(Box.createVerticalStrut(5));

    for (int i = 0; i < fieldKeys.length; i++) {
      for (int j = 0; j < 3; j++) {
        if (fieldKeys[i][j].length() > 0) {
          JLabel label = new JLabel(lang.getString(fieldKeys[i][j], defaultNames[i][j]));
          add(label);
          this.labelFields[i][j] = label;
        } else {
          add(new JLabel());
        }
      }
      for (int j = 0; j < 3; j++) {
        if (fieldKeys[i][j].length() > 0) {
          NumericField field = new NumericField(5);
          field.getDocument().addDocumentListener(listener);
          add(field);
          this.statFields[i][j] = field;
        }
      }

      add(Box.createVerticalStrut(5));
      add(Box.createVerticalStrut(5));
      add(Box.createVerticalStrut(5));
    }
  }

  public void refreshUI()
  {
    LanguageManager lang = LanguageManager.getInstance();
    for (int i = 0; i < fieldKeys.length; i++) {
      for (int j = 0; j < 3; j++) {
        if (labelFields[i][j] != null) {
          labelFields[i][j].setText(lang.getString(fieldKeys[i][j], defaultNames[i][j]));
        }
      }
    }
  }

  public void setFields(DBList list)
    throws DBException
  {
    for (int i = 0; i < databaseNames.length; i++)
      for (int j = 0; j < 3; j++)
        if (this.statFields[i][j] != null)
          this.statFields[i][j].setValue(list.getInteger(databaseNames[i][j]));
  }

  public void getFields(DBList list)
    throws DBException
  {
    for (int i = 0; i < databaseNames.length; i++)
      for (int j = 0; j < 3; j++)
        if (this.statFields[i][j] != null)
          list.setInteger(databaseNames[i][j], this.statFields[i][j].getValue());
  }
}

