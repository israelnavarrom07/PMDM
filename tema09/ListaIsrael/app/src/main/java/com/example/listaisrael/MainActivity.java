package com.example.listaisrael;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";

    private RequestQueue cola;
    private final ArrayList<Freestyler> freestylers = new ArrayList<>();
    private AdaptadorFreestylers adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView rvLista = findViewById(R.id.rvLista);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        rvLista.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adaptador = new AdaptadorFreestylers(freestylers);
        rvLista.setAdapter(adaptador);

        cola = Volley.newRequestQueue(this);
        cargarFreestylers();
    }

    private void cargarFreestylers() {
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> rellenarLista(respuesta),
                error -> {
                });
        cola.add(peticion);
    }

    private void rellenarLista(JSONArray array) {
        freestylers.clear();
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                freestylers.add(new Freestyler(
                        objeto.getInt("id"),
                        objeto.getString("nombre"),
                        objeto.getString("resultado"),
                        objeto.getString("imagen")));
            }
        } catch (JSONException e) {
            Log.e("MainActivity", "Error al leer el JSON", e);
            Toast.makeText(this, "No se pudieron leer los datos", Toast.LENGTH_LONG).show();
        }
        adaptador.notifyDataSetChanged();
    }
}