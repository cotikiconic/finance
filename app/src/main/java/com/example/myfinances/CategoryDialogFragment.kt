package com.example.myfinances

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CategoryDialogFragment : DialogFragment() {
    private lateinit var db: DataBase
    private lateinit var rvCategory: RecyclerView
    private lateinit var adapterCategory: AdapterCategory
    private lateinit var categoriesList: MutableList<Category>

    // Интерфейс для передачи результата
    interface OnCategorySelectedListener {
        fun onCategorySelected(category: Category)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialogfragment_category, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = DataBase(requireContext(), null)
        rvCategory = view.findViewById(R.id.df_rv_caregory)

        categoriesList = db.getAllCategory()
        adapterCategory = AdapterCategory(categoriesList, requireContext()) { category ->
            onCategorySelected(category) // Обработка выбора категории
            db.close()
            dismiss() // Закрываем диалог после выбора
        }
        rvCategory.adapter = adapterCategory
        rvCategory.layoutManager = GridLayoutManager(requireContext(), 4) // 3 колонки

    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(1000, 1000)
        dialog?.window?.setBackgroundDrawableResource(R.drawable.rectangle_rounded25)
    }

    private fun onCategorySelected(category: Category) {
        (activity as? AddTransactionActivity)?.onCategorySelected(category)
    }
}