package com.sportmate.android.data.remote

internal object ApiRoutes {
    private const val API = "api/v1/"
    private const val AUTH = API + "auth/"
    const val REGISTER = AUTH + "register"
    const val LOGIN = AUTH + "login"
    const val REFRESH = AUTH + "refresh"
    const val LOGOUT = AUTH + "logout"
    const val PROFILE = API + "users/me"
    const val GEOGRAPHY_SEARCH = API + "geography/search"
    const val AUTHORIZATION = "Authorization"
    const val QUERY = "query"
    const val PAGE = "page"
    const val SIZE = "size"
    const val BEARER = "Bearer"
}
