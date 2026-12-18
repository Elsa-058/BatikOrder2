package com.example.batikorder.data;

import android.content.Context;

import com.example.batikorder.model.Produk;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

    public class ProdukRepository {

        private final Context context;

        public ProdukRepository(Context context) {
            this.context = context.getApplicationContext();
        }

        public List<Produk> ambilSemuaProduk() {
            try (Reader reader = new InputStreamReader(
                    context.getAssets().open("produk_batik.json"), StandardCharsets.UTF_8)) {
                Type tipeDaftar = new TypeToken<List<Produk>>() {}.getType();
                List<Produk> hasil = new Gson().fromJson(reader, tipeDaftar);
                return hasil != null ? hasil : new ArrayList<>();
            } catch (Exception e) {
                e.printStackTrace();
                return new ArrayList<>();
            }
        }
    }

