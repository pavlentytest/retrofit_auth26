package com.example.myapplication.presentation.navigation


import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.data.api.DummyApi
import com.example.myapplication.data.repository.AuthRepositoryImpl
import com.example.myapplication.data.repository.UserRepositoryImpl
import com.example.myapplication.presentation.screen.login.LoginScreen
import com.example.myapplication.presentation.screen.login.LoginViewModelFactory
import com.example.myapplication.presentation.screen.users.UserDetailScreen
import com.example.myapplication.presentation.screen.users.UserDetailViewModelFactory
import com.example.myapplication.presentation.screen.users.UsersListScreen
import com.example.myapplication.presentation.screen.users.UsersListViewModelFactory
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit = remember {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    val api = remember { retrofit.create(DummyApi::class.java) }

    val authRepository = remember { AuthRepositoryImpl(api, context) }
    val userRepository = remember { UserRepositoryImpl(api) }

    LaunchedEffect(Unit) {
        val token = authRepository.getToken()
        if (token != null) {
            navController.navigate("users") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("users") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                authRepository = authRepository
            )
        }

        composable("users") {
            UsersListScreen(
                navController = navController,
                authRepository = authRepository,
                userRepository = userRepository
            )
        }

        composable(
            "user/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            UserDetailScreen(
                userId = userId,
                navController = navController,
                authRepository = authRepository,
                userRepository = userRepository
            )
        }
    }
}
