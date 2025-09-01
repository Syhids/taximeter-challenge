package com.cabify.codechallenge

import android.content.Context

interface StringProvider {
    fun getString(resId: Int): String
    fun getString(resId: Int, vararg args: Any): String
}

class AndroidResourcesStringProvider(private val context: Context) : StringProvider {
    override fun getString(resId: Int): String = context.getString(resId)
    override fun getString(resId: Int, vararg args: Any): String = context.getString(resId, *args)
}