package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.SpinnerItemBinding

/*class CountryArrayAdapter(context: Context, countryList: List<Country>) : ArrayAdapter<Country>(context, 0, countryList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Use View Binding to inflate the view
        val binding = convertView?.let {
            SpinnerItemBinding.bind(it)
        } ?: SpinnerItemBinding.inflate(LayoutInflater.from(context), parent, false)

        // Initialize the view with data
        //binding.countryImage.setImageResource(getItem(position)!!.image)
        binding.countryName.text = getItem(position)!!.name

        return binding.root
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return getView(position, convertView, parent)
    }
}*/


/*class CountryArrayAdapter(context: Context, countryList: List<String>) : ArrayAdapter<Country>(context, 0, countryList.map { Country(it) }) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Use View Binding to inflate the view
        val binding = convertView?.let {
            SpinnerItemBinding.bind(it)
        } ?: SpinnerItemBinding.inflate(LayoutInflater.from(context), parent, false)

        // Initialize the view with data
        binding.countryName.text = getItem(position)!!.name

        return binding.root
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return getView(position, convertView, parent)
    }
}*/


/*
class CountryArrayAdapter(context: Context, private val countryList: List<String>) : ArrayAdapter<String>(context, 0, countryList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = convertView?.let {
            SpinnerItemBinding.bind(it)
        } ?: SpinnerItemBinding.inflate(LayoutInflater.from(context), parent, false)

        binding.countryName.text = getItem(position)
        return binding.root
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Adjust the position to show the correct item in the dropdown
        val dropdownPosition = if (position >= 1) position else 1
        val binding = convertView?.let {
            SpinnerItemBinding.bind(it)
        } ?: SpinnerItemBinding.inflate(LayoutInflater.from(context), parent, false)

        binding.countryName.text = getItem(dropdownPosition)
        return binding.root
    }

    override fun getCount(): Int {
        // Return the actual count for the dropdown, excluding the first item
        return super.getCount() - 1
    }

    override fun getItem(position: Int): String? {
        // Adjust the position to return the correct item
        return if (position >= 1) super.getItem(position) else super.getItem(0)
    }
}
*/


class CountryArrayAdapter(context: Context, private val countryList: List<String>) : ArrayAdapter<String>(context, 0, countryList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = convertView?.let {
            SpinnerItemBinding.bind(it)
        } ?: SpinnerItemBinding.inflate(LayoutInflater.from(context), parent, false)

        binding.countryName.text = getItem(position)
        return binding.root
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = convertView?.let {
            SpinnerItemBinding.bind(it)
        } ?: SpinnerItemBinding.inflate(LayoutInflater.from(context), parent, false)

        // Adjust the position to show the correct item in the dropdown
        binding.countryName.text = countryList[position]
        return binding.root
    }

    override fun getCount(): Int {
        // Return the actual count for the dropdown
        return countryList.size
    }

    override fun getItem(position: Int): String? {
        // Return the correct item
        return countryList[position]
    }
}


