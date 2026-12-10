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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";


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

        // 1. Los datos: se leen de res/raw/datos.json
        ArrayList<Freestyler> freestylers = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(leerRaw(R.raw.datos));
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                freestylers.add(new Freestyler(
                        objeto.getString("nombre"),
                        objeto.getString("resultado"),
                        objeto.getString("imagen")));
            }
        } catch (IOException | JSONException e) {
            Toast.makeText(this, "No se pudo leer datos.json", Toast.LENGTH_LONG).show();
            Log.e("MainActivity", "Error al leer datos.json", e);
        }

        // 2. La lista: cómo se colocan las filas y quién las pinta
        RecyclerView rvLista = findViewById(R.id.rvLista);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        rvLista.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rvLista.setAdapter(new AdaptadorFreestylers(freestylers));

        // En onCreate, después de crear el adaptador
        RequestQueue cola = Volley.newRequestQueue(this);
        cargarFreestyles();

    }
    private void cargarFreestyles() {
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> {
                    // TODO: llama a rellenarLista(respuesta)
                },
                error -> {
                    // TODO: Log.e(…) y un Toast
                });
        cola.add(peticion);
    }

    private String leerRaw(int recurso) throws IOException {
        InputStream is = getResources().openRawResource(recurso);
        BufferedReader lector = new BufferedReader(new InputStreamReader(is));
        StringBuilder texto = new StringBuilder();
        String linea;
        while ((linea = lector.readLine()) != null) {
            texto.append(linea);
        }
        lector.close();
        return texto.toString();
    }

}