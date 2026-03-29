package com.taxicomparator.app

import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoding
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.*

class MainActivity : AppCompatActivity() {

    // 打车平台配置
    private val platforms = listOf(
        Platform("didi", "滴滴出行", "com.sdu.didi.psnger", "didi://"),
        Platform("amap", "高德打车", "com.autonavi.minimap", "amapuri://"),
        Platform("t3", "T3出行", "com.t3go.passenger", "t3go://"),
        Platform("huaxiaozhu", "花小猪", "com.xiaojukeji.didi", "didi://", listOf("channel=1005")),
        Platform("baidu", "百度打车", "com.baidu.yiqicha", "baiduyiqicha://")
    )

    // 价格结果
    private val results = mutableListOf<PriceResult>()
    private var isComparing = false
    private var currentIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupUI()
    }

    private fun setupUI() {
        // 平台复选框
        val checkboxes = listOf(
            findViewById<CheckBox>(R.id.cb_didi) to platforms[0],
            findViewById<CheckBox>(R.id.cb_amap) to platforms[1],
            findViewById<CheckBox>(R.id.cb_t3) to platforms[2],
            findViewById<CheckBox>(R.id.cb_huaxiaozhu) to platforms[3],
            findViewById<CheckBox>(R.id.cb_baidu) to platforms[4]
        )

        // 起点定位按钮
        findViewById<View>(R.id.btn_location).setOnClickListener {
            getCurrentLocation()
        }

        // 快捷地点按钮
        findViewById<View>(R.id.btn_home).setOnClickListener { 
            setDestination(getString(R.string.home_address))
            showToast("已设置为：家")
        }
        findViewById<View>(R.id.btn_company).setOnClickListener { 
            setDestination(getString(R.string.company_address))
            showToast("已设置为：公司")
        }
        findViewById<View>(R.id.btn_school).setOnClickListener { 
            setDestination(getString(R.string.school_address))
            showToast("已设置为：学校")
        }

        // 开始比价按钮
        findViewById<View>(R.id.btn_compare).setOnClickListener {
            startCompare()
        }
    }

    private fun getCurrentLocation() {
        // 简化处理：使用模拟位置
        findViewById<EditText>(R.id.edt_origin).setText(getString(R.string.current_location))
        showToast("已获取当前位置")
    }

    private fun setDestination(address: String) {
        findViewById<EditText>(R.id.edt_destination).setText(address)
    }

    private fun startCompare() {
        val destination = findViewById<EditText>(R.id.edt_destination).text.toString().trim()
        
        if (destination.isEmpty()) {
            showToast("请输入目的地")
            return
        }

        // 获取选中的平台
        val selectedPlatforms = mutableListOf<Platform>()
        
        if (findViewById<CheckBox>(R.id.cb_didi).isChecked) selectedPlatforms.add(platforms[0])
        if (findViewById<CheckBox>(R.id.cb_amap).isChecked) selectedPlatforms.add(platforms[1])
        if (findViewById<CheckBox>(R.id.cb_t3).isChecked) selectedPlatforms.add(platforms[2])
        if (findViewById<CheckBox>(R.id.cb_huaxiaozhu).isChecked) selectedPlatforms.add(platforms[3])
        if (findViewById<CheckBox>(R.id.cb_baidu).isChecked) selectedPlatforms.add(platforms[4])

        if (selectedPlatforms.isEmpty()) {
            showToast("请至少选择一个平台")
            return
        }

        // 开始比价流程
        isComparing = true
        results.clear()
        currentIndex = 0
        
        findViewById<Button>(R.id.btn_compare).isEnabled = false
        findViewById<Button>(R.id.btn_compare).text = "比价中..."
        
        findViewById<View>(R.id.progress_layout).visibility = View.VISIBLE
        findViewById<View>(R.id.result_layout).visibility = View.GONE

        // 依次打开各App
        openNextApp(selectedPlatforms, destination)
    }

    private fun openNextApp(platforms: List<Platform>, destination: String) {
        if (currentIndex >= platforms.size) {
            // 所有平台都已查询完成
            finishCompare()
            return
        }

        val platform = platforms[currentIndex]
        findViewById<TextView>(R.id.progress_text).text = "正在打开 ${platform.name}..."
        findViewById<ProgressBar>(R.id.progress_bar).progress = ((currentIndex + 1) * 100) / platforms.size

        // 模拟查询价格（实际使用时需要OCR识别屏幕上的价格）
        simulatePriceQuery(platform) { price ->
            results.add(PriceResult(platform.name, price, platform.packageName, platform.scheme))
            
            // 打开App
            openApp(platform, destination)
            
            // 检测并领取优惠券弹窗
            Handler(Looper.getMainLooper()).postDelayed({
                checkAndClaimCoupon()
            }, 1500)
            
            // 延迟后继续下一个
            Handler(Looper.getMainLooper()).postDelayed({
                currentIndex++
                openNextApp(platforms, destination)
            }, 3000) // 每个App停留3秒
        }
    }

    private fun simulatePriceQuery(platform: Platform, callback: (Double) -> Unit) {
        // 模拟价格：15-45元之间，带随机折扣
        val basePrice = 15.0 + Random().nextDouble() * 30
        val discount = if (Random().nextBoolean()) Random().nextDouble() * 10 else 0.0
        val finalPrice = basePrice - discount
        
        Handler(Looper.getMainLooper()).postDelayed({
            callback(finalPrice)
        }, 500)
    }

    private fun openApp(platform: Platform, destination: String) {
        try {
            // 构建深度链接
            val encodedDest = Uri.encode(destination)
            val deepLink = when (platform.id) {
                "didi" -> "didi://?dest_name=$encodedDest&dest_type=address"
                "amap" -> "amapuri://route/plan?dname=$encodedDest&t=0"
                "t3" -> "t3go://search?query=$encodedDest"
                "huaxiaozhu" -> "didi://?dest_name=$encodedDest&dest_type=address&channel=1005"
                "baidu" -> "baiduyiqicha://search?query=$encodedDest"
                else -> platform.scheme
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(deepLink)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            startActivity(intent)
        } catch (e: Exception) {
            showToast("${platform.name} 未安装或无法打开")
        }
    }

    private fun checkAndClaimCoupon() {
        // 提示用户可能有优惠券弹窗
        // 实际实现需要检测屏幕上是否有优惠券相关的UI元素
        // 这里只是提示，用户可以手动领取
    }

    private fun finishCompare() {
        isComparing = false
        
        findViewById<Button>(R.id.btn_compare).isEnabled = true
        findViewById<Button>(R.id.btn_compare).text = getString(R.string.start_compare)
        
        // 按价格排序
        results.sortBy { it.price }
        
        // 显示结果
        displayResults()
    }

    private fun displayResults() {
        findViewById<View>(R.id.progress_layout).visibility = View.GONE
        findViewById<View>(R.id.result_layout).visibility = View.VISIBLE

        // 找到最便宜的
        val cheapest = results.minByOrNull { it.price }
        val secondCheapest = results.getOrNull(1)
        val saving = if (secondCheapest != null) secondCheapest.price - (cheapest?.price ?: 0.0) else 0.0
        
        // 更新最便宜卡片
        findViewById<TextView>(R.id.cheapest_platform).text = cheapest?.platform ?: ""
        findViewById<TextView>(R.id.cheapest_price).text = if (cheapest != null) "¥${String.format("%.2f", cheapest.price)}" else "¥--"

        // 构建结果列表
        val resultList = findViewById<LinearLayout>(R.id.result_list)
        resultList.removeAllViews()

        results.forEachIndexed { index, result ->
            val itemView = layoutInflater.inflate(R.layout.item_result, resultList, false)
            
            itemView.findViewById<TextView>(R.id.tv_rank).text = "${index + 1}"
            itemView.findViewById<TextView>(R.id.tv_platform).text = result.platform
            itemView.findViewById<TextView>(R.id.tv_price).text = "¥${String.format("%.2f", result.price)}"
            
            // 第一名高亮
            if (index == 0) {
                itemView.setBackgroundResource(R.drawable.result_item_cheapest_bg)
            }

            // 去打车按钮
            itemView.findViewById<Button>(R.id.btn_go).setOnClickListener {
                val platform = platforms.find { it.name == result.platform }
                platform?.let { 
                    openApp(it, findViewById<EditText>(R.id.edt_destination).text.toString())
                }
            }

            resultList.addView(itemView)
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // 数据类
    data class Platform(
        val id: String,
        val name: String,
        val packageName: String,
        val scheme: String,
        val extraParams: List<String> = emptyList()
    )

    data class PriceResult(
        val platform: String,
        val price: Double,
        val packageName: String,
        val scheme: String
    )
}
