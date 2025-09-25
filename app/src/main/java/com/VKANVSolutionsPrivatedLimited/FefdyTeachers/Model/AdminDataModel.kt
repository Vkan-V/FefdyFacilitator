package com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model

import com.google.gson.annotations.SerializedName
import android.os.Parcel
import android.os.Parcelable



data class AdminDataModel(
    @SerializedName("status") val status: String,
    @SerializedName("name") val name: String,
    @SerializedName("batches") val batches: List<Batch>,
    @SerializedName("classteacher") val classteacher: List<ClassTeacher>,
    @SerializedName("chatcount") val chatcount: String,
    @SerializedName("subjectteacher") val subjectteacher: List<SubjectTeacher>,
    @SerializedName("school_details") val school_details: SchoolDetails,
)

data class Batch(
    @SerializedName("id") val id: Int,
    @SerializedName("batch") val batch: String
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString() ?: ""
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeString(batch)
    }

    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<Batch> {
        override fun createFromParcel(parcel: Parcel) = Batch(parcel)
        override fun newArray(size: Int) = arrayOfNulls<Batch>(size)
    }
}

data class ClassTeacher(
    @SerializedName("standard") val standard: String,
    @SerializedName("sections") val sections: List<String>
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.createStringArrayList() ?: listOf()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(standard)
        parcel.writeStringList(sections)
    }

    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<ClassTeacher> {
        override fun createFromParcel(parcel: Parcel) = ClassTeacher(parcel)
        override fun newArray(size: Int) = arrayOfNulls<ClassTeacher>(size)
    }
}

data class SubjectTeacher(
    @SerializedName("standard") val standard: String,
    @SerializedName("sections") val sections: List<Section>
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.createTypedArrayList(Section) ?: listOf()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(standard)
        parcel.writeTypedList(sections)
    }

    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<SubjectTeacher> {
        override fun createFromParcel(parcel: Parcel) = SubjectTeacher(parcel)
        override fun newArray(size: Int) = arrayOfNulls<SubjectTeacher>(size)
    }
}

data class Section(
    @SerializedName("section") val section: String,
    @SerializedName("subject") val subject: List<String>
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.createStringArrayList() ?: listOf()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(section)
        parcel.writeStringList(subject)
    }

    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<Section> {
        override fun createFromParcel(parcel: Parcel) = Section(parcel)
        override fun newArray(size: Int) = arrayOfNulls<Section>(size)
    }
}



data class SchoolDetails (val school_id :Int , val school_name :String, val school_logo :String)








