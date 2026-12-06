package com.example.ui.navigation

object KaziRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_NATAFUTA_FUNDI = "natafuta_fundi"
    const val ROUTE_NATAFUTA_KAZI = "natafuta_kazi"
    const val ROUTE_MY_POSTS = "my_posts"
    const val ROUTE_ADMIN = "admin"
    const val ROUTE_JOB_DETAILS = "job_details/{postId}"
    const val ROUTE_MPESA_PAYMENT = "mpesa_payment/{postId}"

    fun jobDetails(postId: Long): String = "job_details/$postId"
    fun mpesaPayment(postId: Long): String = "mpesa_payment/$postId"
}
