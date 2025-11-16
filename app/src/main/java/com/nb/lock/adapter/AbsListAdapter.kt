package com.nb.lock.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CompoundButton
import android.widget.ImageView
import android.widget.TextView


abstract class AbsListAdapter<VH : AbsListAdapter.ViewHolder> : BaseAdapter() {


    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder = if (convertView == null) {
            onCreateViewHolder(parent, getItemViewType(position)).also {
                it.itemView.tag = it
            }
        } else {
            @Suppress("UNCHECKED_CAST")
            convertView.tag as VH
        }
        holder.layoutPosition = position
        onBindViewHolder(holder, position, parent)
        return holder.itemView
    }

    abstract fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH
    abstract fun onBindViewHolder(vh: VH, position: Int, parent: ViewGroup)

    open class ViewHolder(var itemView: View) {
        var layoutPosition = 0

        fun <T : View> getView(id: Int): T? {
            return itemView.findViewById(id)
        }

        fun setText(id: Int, text: CharSequence) {
            getView<TextView>(id)?.text = text
        }

        fun setText(id: Int, resId: Int) {
            getView<TextView>(id)?.setText(resId)
        }

        fun setOnClickListener(id: Int, listener: View.OnClickListener) {
            getView<View>(id)?.setOnClickListener(listener)
        }

        fun setOnLongClickListener(id: Int, listener: View.OnLongClickListener) {
            getView<View>(id)?.setOnLongClickListener(listener)
        }

        fun setOnTouchListener(id: Int, listener: View.OnTouchListener) {
            getView<View>(id)?.setOnTouchListener(listener)
        }

        fun setOnCheckedChangeListener(id: Int, listener: CompoundButton.OnCheckedChangeListener) {
            getView<CompoundButton>(id)?.setOnCheckedChangeListener(listener)
        }

        fun setImageResource(id: Int, resId: Int) {
            getView<ImageView>(id)?.setImageResource(resId)
        }

        fun setImageDrawable(id: Int, drawable: android.graphics.drawable.Drawable) {
            getView<ImageView>(id)?.setImageDrawable(drawable)
        }

        fun setBackgroundResource(id: Int, resId: Int) {
            getView<View>(id)?.setBackgroundResource(resId)
        }

        fun setBackgroundColor(id: Int, color: Int) {
            getView<View>(id)?.setBackgroundColor(color)
        }

        fun setBackground(id: Int, background: android.graphics.drawable.Drawable) {
            getView<View>(id)?.background = background
        }

    }

}
