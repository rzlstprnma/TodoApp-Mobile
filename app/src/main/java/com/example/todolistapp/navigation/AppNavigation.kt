package com.example.todolistapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolistapp.data.Todo
import com.example.todolistapp.ui.screen.AddEditTodoScreen
import com.example.todolistapp.ui.screen.TodoListScreen
import com.example.todolistapp.viewmodel.TodoViewModel

sealed class Screen(val route: String) {
    object TodoList : Screen("todo_list")
    object AddEditTodo : Screen("add_edit_todo?todo_id={todo_id}") {
        fun createRoute(todoId: Int? = null) = "add_edit_todo?todo_id=${todoId ?: -1}"
    }
}

@Composable
fun AppNavigation(viewModel: TodoViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.TodoList.route) {
        composable(Screen.TodoList.route) {
            TodoListScreen(
                viewModel = viewModel,
                onAddTodoClick = {
                    navController.navigate(Screen.AddEditTodo.createRoute())
                },
                onTodoClick = { todo ->
                    navController.navigate(Screen.AddEditTodo.createRoute(todo.id))
                }
            )
        }

        composable(
            route = Screen.AddEditTodo.route,
            arguments = listOf(
                navArgument("todo_id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getInt("todo_id") ?: -1
            val todo = if (todoId != -1) {
                viewModel.todos.value.find { it.id == todoId }
            } else {
                null
            }

            AddEditTodoScreen(
                viewModel = viewModel,
                todo = todo,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
