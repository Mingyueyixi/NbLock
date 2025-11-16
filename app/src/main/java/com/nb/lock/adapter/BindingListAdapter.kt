package com.nb.lock.adapter

import androidx.viewbinding.ViewBinding

abstract class BindingListAdapter<T> : CommonListAdapter<T, BindingListAdapter.BindingHolder>() {

    open class BindingHolder(binding: ViewBinding) : AbsListAdapter.ViewHolder(binding.root) {
        @JvmField
        var itemViewType: Int = 0

        constructor(itemViewType: Int, binding: ViewBinding) : this(binding) {
            this.itemViewType = itemViewType
        }

    }

}