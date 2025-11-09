package ma.ensaf.calculator;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
public class  MainActivity extends AppCompatActivity implements View.OnClickListener {

    ConstraintLayout constraintLayout;
                private TextView resultTv, solutionTv;

                            @Override
                            protected void onCreate(Bundle savedInstanceState) {
                                super.onCreate(savedInstanceState);
                                EdgeToEdge.enable(this);
                                setContentView(R.layout.activity_main2);
                                constraintLayout = findViewById(R.id.main);
                                // Ajustement des marges pour systemBars
                                ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                                    return insets;
                                });

                                resultTv = findViewById(R.id.result_tv);
                                solutionTv = findViewById(R.id.solution_tv);

                                // Initialiser tous les boutons
                                int[] buttonIds = {
                                        R.id.button_c, R.id.button_ac, R.id.button_open_bracket, R.id.button_close_bracket, R.id.button_divide,
                                        R.id.button_7, R.id.button_8, R.id.button_9, R.id.button_multiply,
                                        R.id.button_4, R.id.button_5, R.id.button_6, R.id.button_add,
                                        R.id.button_1, R.id.button_2, R.id.button_3, R.id.button_subs,
                                        R.id.button_0, R.id.button_dot, R.id.button_equal
                                };

                                for (int id : buttonIds) {
                                    Button b = findViewById(id);
                                    b.setOnClickListener(this);
                                }
                            }

                            @Override
                            public void onClick(View v) {
                                Button button = (Button) v;
                                String buttonText = button.getText().toString();
                                String dataToCalculate = solutionTv.getText().toString();

                                switch (buttonText.toUpperCase()) { // ignore case pour AC/C
                                    case "AC":
                                        solutionTv.setText("");
                                        resultTv.setText("0");
                                        return;

                                    case "C":
                                        if (dataToCalculate.length() > 0) {
                                            dataToCalculate = dataToCalculate.substring(0, dataToCalculate.length() - 1);
                                            solutionTv.setText(dataToCalculate);
                                        }
                                        return;

                                    case "=":
                                        String result = getResult(dataToCalculate);
                                        resultTv.setText(result);
                                        return;

                                    default:
                                        dataToCalculate += buttonText;
                                        solutionTv.setText(dataToCalculate);
                                }

                                // Mettre à jour le résultat en temps réel
                                String finalResult = getResult(dataToCalculate);
                                if (!finalResult.equals("Err")) {
                                    resultTv.setText(finalResult);
                                }
                            }

                            private String getResult(String data) {
                                try {
                                    // Remplacer les symboles visuels par les opérateurs
                                    data = data.replaceAll("÷", "/");
                                    data = data.replaceAll("×", "*");
                                    double result = eval(data);
                                    if (result == (long) result) {
                                        return String.format("%d", (long) result);
                                    } else {
                                        return String.format("%.2f", result);
                                    }
                                } catch (Exception e) {
                                    return "Err";
                                }
                            }

                            // Fonction principale d’évaluation
                            public static double eval(String s) {
                                s = s.replace(" ", "");

                                while (s.contains("(")) {
                                    int debut = s.lastIndexOf('(');
                                    int fin = s.indexOf(')', debut);
                                    if (fin == -1) break;

                                    String sousExpr = s.substring(debut + 1, fin);
                                    double resultat = calculerSansParentheses(sousExpr);

                                    s = s.substring(0, debut) + resultat + s.substring(fin + 1);
                                }

                                return calculerSansParentheses(s);
                            }

                            private static double calculerSansParentheses(String s) {
                                while (s.contains("*") || s.contains("/")) {
                                    int pos = -1;
                                    char op = ' ';

                                    for (int i = 1; i < s.length(); i++) {
                                        if (s.charAt(i) == '*' || s.charAt(i) == '/') {
                                            pos = i;
                                            op = s.charAt(i);
                                            break;
                                        }
                                    }

                                    if (pos == -1) break;

                                    int debut = trouverDebutNombre(s, pos);
                                    int fin = trouverFinNombre(s, pos);

                                    double gauche = Double.parseDouble(s.substring(debut, pos));
                                    double droite = Double.parseDouble(s.substring(pos + 1, fin));

                                    double resultat = (op == '*') ? gauche * droite : gauche / droite;

                                    s = s.substring(0, debut) + resultat + s.substring(fin);
                                }

                                double resultat = 0;
                                int i = 0;

                                boolean negatif = false;
                                if (s.length() > 0 && s.charAt(0) == '-') {
                                    negatif = true;
                                    i = 1;
                                }

                                StringBuilder nb = new StringBuilder();
                                while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) {
                                    nb.append(s.charAt(i));
                                    i++;
                                }
                                if (nb.length() == 0) return 0;
                                resultat = Double.parseDouble(nb.toString());
                                if (negatif) resultat = -resultat;

                                while (i < s.length()) {
                                    char op = s.charAt(i);
                                    i++;

                                    nb = new StringBuilder();
                                    while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) {
                                        nb.append(s.charAt(i));
                                        i++;
                                    }

                                    if (nb.length() == 0) break;
                                    double valeur = Double.parseDouble(nb.toString());

                                    if (op == '+') resultat += valeur;
                                    else if (op == '-') resultat -= valeur;
                                }

                                return resultat;
                            }

                            private static int trouverDebutNombre(String s, int pos) {
                                int debut = pos - 1;
                                while (debut > 0 && (Character.isDigit(s.charAt(debut - 1)) || s.charAt(debut - 1) == '.')) {
                                    debut--;
                                }
                                if (debut > 0 && s.charAt(debut - 1) == '-') {
                                    debut--;
                                }
                                return debut;
                            }

                            private static int trouverFinNombre(String s, int pos) {
                                int fin = pos + 1;
                                while (fin < s.length() && (Character.isDigit(s.charAt(fin)) || s.charAt(fin) == '.')) {
                                    fin++;
                                }
                                return fin;
                            }

                            @Override
                            public boolean onCreateOptionsMenu(Menu menu) {
                                getMenuInflater().inflate(R.menu.main_menu, menu);
                                return true;
                            }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.item1) {
            Toast.makeText(this, "standard", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.item2) {
            Toast.makeText(this, "scientifique", Toast.LENGTH_SHORT).show();
            setContentView(R.layout.scientifique);
            return true;

        } else if (id == R.id.item3) {
            Toast.makeText(this, "mode convertisseur", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.item4) {
            Toast.makeText(this, "convertisseur_devise", Toast.LENGTH_SHORT).show();
            setContentView(R.layout.devise);
            return true;

        } else if (id == R.id.item5) {
            Toast.makeText(this, "convertisseur_temperature", Toast.LENGTH_SHORT).show();
            setContentView(R.layout.temperature);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}


