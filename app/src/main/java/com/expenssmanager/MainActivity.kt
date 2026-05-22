package com.expenssmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.expenssmanager.data.Categories
import com.expenssmanager.ui.ExpenseViewModel
import com.expenssmanager.ui.screens.AddExpenseScreen
import com.expenssmanager.ui.screens.CategoryDetailScreen
import com.expenssmanager.ui.screens.DashboardScreen
import com.expenssmanager.ui.theme.ExpenssManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenssManagerTheme {
                ExpenseApp()
            }
        }
    }
}

@Composable
fun ExpenseApp() {
    val navController = rememberNavController()
    val viewModel: ExpenseViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.Dashboard) {
        composable(Routes.Dashboard) {
            DashboardScreen(
                viewModel = viewModel,
                onAddExpenseClick = { navController.navigate(Routes.expenseForm()) },
                onCategoryClick = { category ->
                    navController.navigate(Routes.categoryDetail(category))
                },
                onEditExpense = { expenseId ->
                    navController.navigate(Routes.expenseForm(expenseId = expenseId))
                }
            )
        }
        composable(
            route = Routes.CategoryDetail,
            arguments = listOf(navArgument("categoryIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val categoryIndex = backStackEntry.arguments?.getInt("categoryIndex") ?: 0
            val category = Categories.ALL.getOrElse(categoryIndex) { Categories.MESS }
            CategoryDetailScreen(
                viewModel = viewModel,
                category = category,
                onNavigateBack = { navController.popBackStack() },
                onAddExpense = { selectedCategory ->
                    navController.navigate(Routes.expenseForm(category = selectedCategory))
                },
                onEditExpense = { expenseId ->
                    navController.navigate(Routes.expenseForm(expenseId = expenseId))
                }
            )
        }
        composable(
            route = Routes.ExpenseForm,
            arguments = listOf(
                navArgument("categoryIndex") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("expenseId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val categoryIndex = backStackEntry.arguments?.getInt("categoryIndex") ?: -1
            val expenseId = backStackEntry.arguments?.getLong("expenseId")?.takeIf { it > 0L }
            val initialCategory = Categories.ALL.getOrNull(categoryIndex)
            AddExpenseScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                expenseId = expenseId,
                initialCategory = initialCategory
            )
        }
    }
}

private object Routes {
    const val Dashboard = "dashboard"
    const val CategoryDetail = "category/{categoryIndex}"
    const val ExpenseForm = "expense_form?categoryIndex={categoryIndex}&expenseId={expenseId}"

    fun categoryDetail(category: String): String {
        val index = Categories.ALL.indexOf(category).takeIf { it >= 0 } ?: 0
        return "category/$index"
    }

    fun expenseForm(category: String? = null, expenseId: Long = 0L): String {
        val categoryIndex = category?.let { Categories.ALL.indexOf(it) } ?: -1
        return "expense_form?categoryIndex=$categoryIndex&expenseId=$expenseId"
    }
}
