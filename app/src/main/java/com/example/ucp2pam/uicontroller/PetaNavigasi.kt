package com.example.ucp2pam.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.uicontroller.route.DestinasiDetail
import com.example.ucp2pam.uicontroller.route.DestinasiEdit
import com.example.ucp2pam.uicontroller.route.DestinasiEntry
import com.example.ucp2pam.uicontroller.route.DestinasiHome
import com.example.ucp2pam.uicontroller.route.DestinasiLogin
import com.example.ucp2pam.view.HalamanDetail
import com.example.ucp2pam.view.HalamanEdit
import com.example.ucp2pam.view.HalamanEntry
import com.example.ucp2pam.view.HalamanHome
import com.example.ucp2pam.view.HalamanLogin

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}