package uz.kmax.tarixtest.presentation.ui.fragment.main.content

import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.tarixtest.R
import uz.kmax.tarixtest.data.adapter.HistoricalPersonListAdapter
import uz.kmax.tarixtest.data.ads.AdsManager
import uz.kmax.tarixtest.data.tools.filter.Filter
import uz.kmax.tarixtest.data.tools.firebase.FirebaseManager
import uz.kmax.tarixtest.data.tools.tools.SharedPref
import uz.kmax.tarixtest.data.tools.tools.onFragmentBackPressed
import uz.kmax.tarixtest.databinding.FragmentHistoricalPersonListBinding
import uz.kmax.tarixtest.domain.models.content.HistoricalPersonListData
import uz.kmax.tarixtest.presentation.ui.fragment.main.MenuFragment
import javax.inject.Inject

@AndroidEntryPoint
class HistoricalPersonListFragment : BaseFragmentWC<FragmentHistoricalPersonListBinding>(FragmentHistoricalPersonListBinding::inflate) {
    private var adapter = HistoricalPersonListAdapter()
    private lateinit var firebaseManager : FirebaseManager
    private var dataFilter = Filter()
    private var language = ""
    private var personPath : String = ""
    private var fullList = ArrayList<HistoricalPersonListData>()

    @Inject
    lateinit var sharedPref: SharedPref

    @Inject
    lateinit var adsManager: AdsManager

    override fun onViewCreated() {
        val window = requireActivity().window
        // statusBarColor handled by MainActivity

        adsManager.init()

        adsManager.setOnAdDismissListener {
            startMainFragment(HistoricalPersonFragment(personPath))
        }

        firebaseManager = FirebaseManager()
        language = sharedPref.getLanguage().toString()

        onFragmentBackPressed {
            startMainFragment(MenuFragment())
        }

        binding.back.setOnClickListener {
            startMainFragment(MenuFragment())
        }

        getHistoricalPersonListData()

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // Search logic
        binding.searchEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        adapter.setOnItemSendListener { path ->
            personPath = path.personLocation
            adsManager.showAds(requireActivity()){
                startMainFragment(HistoricalPersonFragment(path.personLocation))
            }
        }
    }

    private fun filterList(query: String) {
        val filteredList = if (query.isEmpty()) {
            fullList
        } else {
            val result = ArrayList<HistoricalPersonListData>()
            for (item in fullList) {
                if (item.personName.contains(query, ignoreCase = true)) {
                    result.add(item)
                }
            }
            result
        }
        adapter.setItems(filteredList)
    }

    private fun getHistoricalPersonListData() {
        firebaseManager.observeList("Content/$language/HistoricalPersonList", HistoricalPersonListData::class.java){
            if (it != null){
                fullList = dataFilter.filterHistoricalPerson(it)
                adapter.setItems(fullList)
            }
        }
    }
}
