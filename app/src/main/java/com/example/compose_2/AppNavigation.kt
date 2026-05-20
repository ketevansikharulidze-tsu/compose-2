package com.example.compose_2

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.compose_2.ui.routes.LoginRoute
import com.example.compose_2.ui.routes.ShoppingRoute
import com.example.compose_2.ui.screens.LoginScreen
import com.example.compose_2.ui.screens.ShoppingScreen

// =========================================================================
// ნავიგაციის გრაფი: AppNavigation (The Central Hub)
// =========================================================================
//
// 💡 რა არის ამ ფაილის არქიტექტურული პასუხისმგებლობა?
// ეს ფუნქცია არის აპლიკაციის "მოძრაობის რეგულირებადი". ის აკავშირებს
// დამოუკიდებელ ეკრანებს ერთმანეთთან.
//
// 💡 ოქროს წესი (Separation of Concerns):
// არც LoginScreen-მა და არც ShoppingScreen-მა არ იციან ერთმანეთის არსებობის
// შესახებ და არც "navController" შედის მათში პარამეტრად. მათ აკავშირებს მხოლოდ
// ეს ფაილი. ეს ეკრანებს ხდის სრულიად იზოლირებულს და ხელახლა გამოყენებადს.
// =========================================================================

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {

    // 1. ვქმნით ნავიგაციის მთავარ კონტროლერს (navController).
    // rememberNavController() ინახავს ნავიგაციის მიმდინარე მდგომარეობას
    // (რომელ ეკრანზე ვართ, რა არის წინა ეკრანების ისტორია/BackStack) ეკრანის გადახატვისას.
    val navController = rememberNavController()

    // 2. NavHost არის "კონტეინერი", სადაც ეკრანები ჩაენაცვლება ერთმანეთს.
    NavHost(
        navController = navController,
        startDestination = LoginRoute, // მივუთითებთ საწყის წერტილს (რომელი ეკრანით დაიწყოს)
        modifier = modifier            // MainActivity-დან წამოღებული უსაფრთხო პადინგებისთვის (Scaffold)
    ) {

        // =====================================================================
        // ა) ლოგინ ეკრანის განმარტება (Login Destination)
        // =====================================================================
        // კომპილატორს ვეუბნებით: როცა მისამართი არის "LoginRoute", გახსენი ეს ბლოკი.
        composable<LoginRoute> {
            LoginScreen(
                // LoginScreen გარე სამყაროს მხოლოდ კოლბექით (Callback) ელაპარაკება:
                onLoginSuccess = { name ->
                    // 💡 აქ ხდება ნავიგაცია: როცა ლოგინი წარმატებულია,
                    // navController-ს ვეუბნებით გადავიდეს ShoppingRoute მისამართზე
                    // და კლასის კონსტრუქტორშივე ვატანთ სახელს (username).
                    navController.navigate(ShoppingRoute(username = name))
                }
            )
        }

        // =====================================================================
        // ბ) შოპინგ ეკრანის განმარტება (Shopping Destination)
        // =====================================================================
        // კომპილატორს ვეუბნებით: როცა მისამართი არის "ShoppingRoute", გახსენი ეს ბლოკი.
        // backStackEntry შეიცავს ინფორმაციას ამ კონკრეტული მარშრუტის შესახებ (მ.შ. არგუმენტებს).
        composable<ShoppingRoute> { backStackEntry ->

            // 💡 TYPE-SAFE არგუმენტის ამოღება:
            // .toRoute() ფუნქცია ავტომატურად ძებნის გზაში ჩაყოლებულ მონაცემებს,
            // ამოწმებს ტიპს და გვიბრუნებს გამზადებულ "ShoppingRoute" ობიექტს.
            // აქ აღარ გვჭირდება ძველებური Bundle-ები ან ხელით String-ების ამოღება.
            val args = backStackEntry.toRoute<ShoppingRoute>()

            // ვხსნით უშუალოდ შოპინგის ეკრანს და არგუმენტებიდან ამოღებულ
            // სახელს (args.username) პირდაპირ გადავცემთ პარამეტრად.
            ShoppingScreen(username = args.username)
        }
    }
}