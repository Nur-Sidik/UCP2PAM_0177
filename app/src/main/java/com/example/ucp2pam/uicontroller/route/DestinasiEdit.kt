package com.example.ucp2pam.uicontroller.route

import com.example.ucp2pam.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "item_edit"
    override val titleRes = R.string.edit_hewan
    const val itemIdArg = "idHewan"
    val routeWithArgs = "$route/{$itemIdArg}"
}