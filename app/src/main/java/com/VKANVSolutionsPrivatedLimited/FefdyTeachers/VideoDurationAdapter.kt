package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.LayerDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.Chapter
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ChapterVideo
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ChildadaptervideotrackingBinding
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.VideodurationCustomBinding

class VideoDurationAdapter(val list: List<Chapter>) :
    RecyclerView.Adapter<VideoDurationAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: VideodurationCustomBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(model: Chapter) {

            binding.topicname.text = model.chaptername ?: ""


            if (!model.chaptervideos.isNullOrEmpty()) {
                val childAdapter = childVideoTrackingAdapter(model.chaptervideos)
                binding.videosRecyclerview.layoutManager = LinearLayoutManager(binding.videosRecyclerview.context, LinearLayoutManager.VERTICAL, false)
                binding.videosRecyclerview.adapter = childAdapter
            }else{

            }


        }

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VideoDurationAdapter.ViewHolder {
        val binding =
            VideodurationCustomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoDurationAdapter.ViewHolder, position: Int) {
        val listdata = list[position]
        holder.bind(listdata)

    }

    override fun getItemCount(): Int {
        return list.size
    }
}


class childVideoTrackingAdapter(val childList: List<ChapterVideo>) :
    RecyclerView.Adapter<childVideoTrackingAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ChildadaptervideotrackingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(model: ChapterVideo) {

            binding.videoTV.text = model.category_name ?: ""

            val layerDrawable = binding.progressBarOne.progressDrawable as LayerDrawable
            val progressDrawable =
                layerDrawable.findDrawableByLayerId(android.R.id.progress) as ClipDrawable

            val progressColor = if (model.seen_percent.toInt() == 100) {
                0xFF00FF00.toInt()
            } else {
                0xFFFF0000.toInt()
            }

            if (model.seen_percent.toInt() == 100) {
                Log.e("TAG", "bind:::!111")
                binding.progressBarOne.progress = model.seen_percent.toInt() ?: 0
                progressDrawable.colorFilter =
                    PorterDuffColorFilter(progressColor, PorterDuff.Mode.SRC_IN)
            } else {
                Log.e("TAG", "bind:::!22222")
                binding.progressBarOne.progress = model.seen_percent.toInt() ?: 0
                progressDrawable.colorFilter =
                    PorterDuffColorFilter(progressColor, PorterDuff.Mode.SRC_IN)
            }

        }

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): childVideoTrackingAdapter.ViewHolder {
        val binding = ChildadaptervideotrackingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: childVideoTrackingAdapter.ViewHolder, position: Int) {
        val list = childList[position]
        holder.bind(list)
    }

    override fun getItemCount(): Int {
        return childList.size
    }
}



