package com.zikrul.tugasku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zikrul.tugasku.ui.screen.TaskDetailScreen
import com.zikrul.tugasku.ui.screen.TaskFormScreen
import com.zikrul.tugasku.ui.screen.TaskListScreen

/**
 * Daftar "alamat" (route) untuk setiap layar.
 */
object TugasKuRoutes {
    const val ARG_TASK_ID = "taskId"
    const val NO_TASK_ID = -1L

    const val DAFTAR = "daftar"
    const val DETAIL = "detail/{$ARG_TASK_ID}"
    const val FORM = "form?$ARG_TASK_ID={$ARG_TASK_ID}"

    fun detail(taskId: Long) = "detail/$taskId"

    // form() → Tambah, form(id) → Ubah
    fun form(taskId: Long = NO_TASK_ID) = "form?$ARG_TASK_ID=$taskId"
}

/**
 * NAVIGATION COMPOSE: menghubungkan 3 layar.
 * Daftar → Detail → Form (Ubah), dan Daftar → Form (Tambah).
 */
@Composable
fun TugasKuNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = TugasKuRoutes.DAFTAR
    ) {
        // Layar 1: Daftar Tugas
        composable(route = TugasKuRoutes.DAFTAR) {
            TaskListScreen(
                onTaskClick = { taskId -> navController.navigate(TugasKuRoutes.detail(taskId)) },
                onAddClick = { navController.navigate(TugasKuRoutes.form()) }
            )
        }

        // Layar 2: Detail Tugas (wajib membawa taskId)
        composable(
            route = TugasKuRoutes.DETAIL,
            arguments = listOf(navArgument(TugasKuRoutes.ARG_TASK_ID) { type = NavType.LongType })
        ) {
            TaskDetailScreen(
                onNavigateBack = { navController.navigateUp() },
                onEditClick = { taskId -> navController.navigate(TugasKuRoutes.form(taskId)) }
            )
        }

        // Layar 3: Form Tambah/Ubah (taskId opsional, default -1 = Tambah)
        composable(
            route = TugasKuRoutes.FORM,
            arguments = listOf(navArgument(TugasKuRoutes.ARG_TASK_ID) {
                type = NavType.LongType
                defaultValue = TugasKuRoutes.NO_TASK_ID
            })
        ) {
            TaskFormScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}
