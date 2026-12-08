package com.example.ucp2pam.view.navigation


object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "list"
    const val DETAIL = "detail/{id}"
    const val FORM_ADD = "form"
    const val FORM_EDIT = "form/{id}"

    fun detail(id: Int) = "detail/$id"
    fun formEdit(id: Int) = "form/$id"
}
