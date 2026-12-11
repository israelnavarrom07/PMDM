package com.example.listaisrael;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONException;
import org.json.JSONObject;

public class DetalleActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private ImageView ivImagen;
    private TextView tvNombre;
    private TextView tvResultado;
    private TextView tvMensaje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_detalle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ivImagen = findViewById(R.id.ivImagen);
        tvNombre = findViewById(R.id.tvNombre);
        tvResultado = findViewById(R.id.tvResultado);
        tvMensaje = findViewById(R.id.tvMensaje);

        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        String url = Uri.parse("http://10.0.2.2/api/ver.php").buildUpon()
                .appendQueryParameter("id", String.valueOf(id))
                .build().toString();

        RequestQueue cola = Volley.newRequestQueue(this);
        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.GET, url, null,
                respuesta -> mostrarFreestyler(respuesta),
                error -> {
                    Log.e("DetalleActivity", "Error de red", error);
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        tvMensaje.setText("Este freestyler ya no está en el servidor");
                    } else {
                        tvMensaje.setText("No se ha podido conectar con el servidor");
                    }
                    tvMensaje.setVisibility(View.VISIBLE);
                });
        cola.add(peticion);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void mostrarFreestyler(JSONObject objeto) {
        try {
            String nombre = objeto.getString("nombre");
            tvNombre.setText(nombre);
            tvResultado.setText(objeto.getString("resultado"));
            Glide.with(this).load(objeto.getString("imagen")).into(ivImagen);
            getSupportActionBar().setTitle(nombre);
        } catch (JSONException e) {
            Log.e("DetalleActivity", "Error al leer el JSON", e);
        }
    }
}