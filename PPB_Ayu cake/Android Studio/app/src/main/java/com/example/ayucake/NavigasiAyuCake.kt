package com.example.ayucake

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ayucake.view.HalamanAdmin
import com.example.ayucake.view.HalamanBeranda
import com.example.ayucake.view.HalamanDaftar
import com.example.ayucake.view.HalamanFaq
import com.example.ayucake.view.HalamanKatalog
import com.example.ayucake.view.HalamanKategori
import com.example.ayucake.view.HalamanLogin
import com.example.ayucake.view.HalamanPesanan
import com.example.ayucake.view.HalamanProduk
import com.example.ayucake.viewmodel.ViewModelFaq
import com.example.ayucake.viewmodel.ViewModelKatalog
import com.example.ayucake.viewmodel.ViewModelKategori
import com.example.ayucake.viewmodel.ViewModelPesanan
import com.example.ayucake.viewmodel.ViewModelProduk
import com.example.ayucake.viewmodel.ViewModelSesi

@Composable
fun NavigasiAyuCake(sesi: ViewModelSesi = viewModel()) {
    val navController = rememberNavController()
    val halaman by navController.currentBackStackEntryAsState()
    val rute = halaman?.destination?.route
    val peran = sesi.sesi?.peran
    val view = LocalView.current

    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = rute !in listOf("beranda", "menu_admin", "katalog")
            controller.isAppearanceLightNavigationBars = rute != "beranda"
        }
    }

    LaunchedEffect(peran, rute) {
        if (peran == null && rute != null && rute !in listOf("beranda", "login", "daftar")) {
            navController.navigate("beranda") {
                popUpTo("beranda") { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = "beranda") {
        composable("beranda") {
            HalamanBeranda(onMasuk = { navController.navigate("login") })
        }
        composable("login") {
            HalamanLogin(
                onDaftar = { navController.navigate("daftar") },
                onBerhasil = { akun ->
                    sesi.mulaiSesi(akun)
                    val tujuan = if (akun.peran == "admin") "menu_admin" else "katalog"
                    navController.navigate(tujuan) { popUpTo("beranda") }
                }
            )
        }
        composable("daftar") {
            HalamanDaftar(onKembaliKeLogin = { navController.popBackStack() })
        }
        composable("katalog") {
            if (sesi.sesi?.peran == "pelanggan") {
                val vm = viewModel { ViewModelKatalog(sesi) }
                HalamanKatalog(
                    vm = vm,
                    sedangKeluar = sesi.sedangKeluar,
                    onKeluar = sesi::keluar,
                    onPesanan = { navController.navigate("pesanan_saya") }
                )
            }
        }
        composable("pesanan_saya") {
            if (sesi.sesi?.peran == "pelanggan") {
                val vm = viewModel { ViewModelPesanan(sesi) }
                HalamanPesanan(vm, admin = false, onKembali = { navController.popBackStack() })
            }
        }
        composable("menu_admin") {
            if (sesi.sesi?.peran == "admin") {
                HalamanAdmin(
                    sedangKeluar = sesi.sedangKeluar,
                    onKeluar = sesi::keluar,
                    onKategori = { navController.navigate("kategori") },
                    onProduk = { navController.navigate("produk") },
                    onPesanan = { navController.navigate("pesanan_masuk") },
                    onFaq = { navController.navigate("faq_admin") }
                )
            }
        }
        composable("faq_admin") {
            if (sesi.sesi?.peran == "admin") {
                val vm = viewModel { ViewModelFaq(sesi) }
                HalamanFaq(vm, onKembali = { navController.popBackStack() })
            }
        }
        composable("kategori") {
            if (sesi.sesi?.peran == "admin") {
                val vm = viewModel { ViewModelKategori(sesi) }
                HalamanKategori(vm, onKembali = { navController.popBackStack() })
            }
        }
        composable("produk") {
            if (sesi.sesi?.peran == "admin") {
                val vm = viewModel { ViewModelProduk(sesi) }
                HalamanProduk(vm, onKembali = { navController.popBackStack() })
            }
        }
        composable("pesanan_masuk") {
            if (sesi.sesi?.peran == "admin") {
                val vm = viewModel { ViewModelPesanan(sesi) }
                HalamanPesanan(vm, admin = true, onKembali = { navController.popBackStack() })
            }
        }
    }
}
