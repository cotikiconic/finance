package com.example.myfinances

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PhotoDialogFragment : DialogFragment() {
    private lateinit var db: DataBase
    private lateinit var rvPhoto: RecyclerView
    private lateinit var adapterPhoto: AdapterPhoto
    private lateinit var photosList: MutableList<Photo>

    // Интерфейс для передачи результата
    interface OnPhotoSelectedListener {
        fun onPhotoSelected(photo: Photo)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialogfragment_photo, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = DataBase(requireContext(), null)
        rvPhoto = view.findViewById(R.id.df_rv_photo)

        photosList = db.getAllPhotos()

        adapterPhoto = AdapterPhoto(photosList, requireContext()) { photo ->
            onPhotoSelected(photo) // Обработка выбора категории
            db.close()
            dismiss() // Закрываем диалог после выбора
        }
        rvPhoto.adapter = adapterPhoto
        rvPhoto.layoutManager = GridLayoutManager(requireContext(), 3) // 3 колонки

    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(900, 900)
        dialog?.window?.setBackgroundDrawableResource(R.drawable.rectangle_rounded25)
    }
    private fun onPhotoSelected(photo: Photo) {
        (activity as? SettingsActivity)?.onPhotoSelected(photo)
    }
}