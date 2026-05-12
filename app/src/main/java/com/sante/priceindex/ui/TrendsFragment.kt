package com.sante.priceindex.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.sante.priceindex.adapter.TrendAdapter
import com.sante.priceindex.database.AppDatabase
import com.sante.priceindex.databinding.FragmentTrendsBinding
import com.sante.priceindex.model.Product
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.R
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.viewmodel.MainViewModel
import com.sante.priceindex.viewmodel.ViewModelFactory
import androidx.recyclerview.widget.LinearLayoutManager

class TrendsFragment : Fragment() {
    private var _binding: FragmentTrendsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TrendAdapter
    private var selectedProductId: Int = -1

    private val viewModel: MainViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = AppRepository(database.appDao())
        val prefManager = PrefManager(requireContext())
        ViewModelFactory(repository, prefManager)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTrendsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = TrendAdapter { product ->
            selectedProductId = product.id
            adapter.setSelectedProduct(product.id)
            renderTrendChart(product)
        }
        binding.rvTrends.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrends.adapter = adapter
        
        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
            if (products.isNotEmpty()) {
                val selected = products.firstOrNull { it.id == selectedProductId } ?: products.first()
                selectedProductId = selected.id
                adapter.setSelectedProduct(selected.id)
                renderTrendChart(selected)
            }
        }
        
        configureChart()
    }

    private fun configureChart() {
        val muted = requireContext().getColor(R.color.trends_muted)
        val text = requireContext().getColor(R.color.trends_text)
        val border = requireContext().getColor(R.color.trends_border)
        binding.lineChart.apply {
            description.isEnabled = false
            legend.textColor = text
            setNoDataText("No trend data yet")
            setNoDataTextColor(muted)
            setTouchEnabled(true)
            setPinchZoom(true)
            setScaleEnabled(true)
            extraBottomOffset = 8f

            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.textColor = muted
            xAxis.setDrawGridLines(false)
            xAxis.axisLineColor = border
            xAxis.granularity = 1f

            axisLeft.textColor = muted
            axisLeft.gridColor = border
            axisLeft.axisLineColor = border
            axisRight.isEnabled = false
            invalidate()
        }
    }

    private fun renderTrendChart(product: Product) {
        val trendValues = when (product.trend) {
            "UP" -> listOf(0.82f, 0.9f, 0.96f, 1.02f, 1.08f, 1.14f)
            "DOWN" -> listOf(1.16f, 1.11f, 1.06f, 1.0f, 0.96f, 0.92f)
            else -> listOf(0.98f, 1.0f, 1.02f, 1.01f, 1.03f, 1.04f)
        }
        val entries = trendValues.mapIndexed { index, factor ->
            Entry((index + 1).toFloat(), (product.sellingPrice * factor).toFloat())
        }

        val accent = requireContext().getColor(R.color.trends_accent)
        val text = requireContext().getColor(R.color.trends_text)

        val dataSet = LineDataSet(entries, "${product.productName} trend").apply {
            color = accent
            valueTextColor = accent
            valueTextSize = 11f
            lineWidth = 3f
            circleRadius = 4.5f
            setCircleColor(accent)
            setDrawCircleHole(false)
            setDrawFilled(true)
            fillColor = accent
            fillAlpha = 28
            highLightColor = text
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        binding.tvSelectedTrendTitle.text = "${product.productName} digital trend"
        binding.tvSelectedTrendSummary.text = when (product.trend) {
            "UP" -> "Demand is picking up. Consider stocking early at today's rate."
            "DOWN" -> "Momentum is cooling. Recheck buying volume before restocking."
            else -> "Movement is steady. This item is suitable for balanced planning."
        }
        binding.lineChart.data = LineData(dataSet)
        binding.lineChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
