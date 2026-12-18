package com.example.batikorder;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.ActivityMainBinding;
import com.example.batikorder.ui.DashboardFragment;
import com.example.batikorder.ui.JadwalFragment;
import com.example.batikorder.ui.PesananFragment;
import com.example.batikorder.ui.ProdukFragment;
import com.example.batikorder.ui.RiwayatFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new BatikRepository(this).isiDataContohJikaPerlu();

        binding.bottomNav.setItemActiveIndicatorEnabled(false);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.menu_produk) {
                fragment = new ProdukFragment();
            } else if (id == R.id.menu_pesanan) {
                fragment = new PesananFragment();
            } else if (id == R.id.menu_jadwal) {
                fragment = new JadwalFragment();
            } else if (id == R.id.menu_riwayat) {
                fragment = new RiwayatFragment();
            } else {
                fragment = new DashboardFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.menu_dashboard);
        }
    }
}
