package com.expiryoracle.app.presentation.components

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.result.ObjectPack

@get:StringRes
val ObjectPack.nameRes: Int
    get() = when (this) {
        ObjectPack.NONE -> R.string.object_pack_none
        ObjectPack.CAT -> R.string.object_pack_cat
        ObjectPack.KETTLE -> R.string.object_pack_kettle
        ObjectPack.CHAIR -> R.string.object_pack_chair
        ObjectPack.SANDWICH -> R.string.object_pack_sandwich
        ObjectPack.REMOTE -> R.string.object_pack_remote
    }

@get:ArrayRes
val ObjectPack.explanationsRes: Int
    get() = when (this) {
        ObjectPack.NONE -> R.array.result_explanations
        ObjectPack.CAT -> R.array.pack_cat_explanations
        ObjectPack.KETTLE -> R.array.pack_kettle_explanations
        ObjectPack.CHAIR -> R.array.pack_chair_explanations
        ObjectPack.SANDWICH -> R.array.pack_sandwich_explanations
        ObjectPack.REMOTE -> R.array.pack_remote_explanations
    }

@get:ArrayRes
val ObjectPack.conclusionsRes: Int
    get() = when (this) {
        ObjectPack.NONE -> R.array.result_conclusions
        ObjectPack.CAT -> R.array.pack_cat_conclusions
        ObjectPack.KETTLE -> R.array.pack_kettle_conclusions
        ObjectPack.CHAIR -> R.array.pack_chair_conclusions
        ObjectPack.SANDWICH -> R.array.pack_sandwich_conclusions
        ObjectPack.REMOTE -> R.array.pack_remote_conclusions
    }
