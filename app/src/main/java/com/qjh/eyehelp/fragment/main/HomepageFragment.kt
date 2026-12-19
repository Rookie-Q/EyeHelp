package com.qjh.eyehelp.fragment.main

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout

import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.bumptech.glide.Glide
import com.csdn.roundview.RoundLinearLayout

import com.youth.banner.Banner
import com.youth.banner.BannerConfig
import com.youth.banner.Transformer
import com.youth.banner.listener.OnBannerListener
import com.youth.banner.loader.ImageLoader

import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentActivity
import com.qjh.eyehelp.activities.main.homepage.article.ArticleActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn.ClockInActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription.MedicinePrescriptionActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.visionCenter.VisionCenterActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard.VisionStandardActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection.DataCollectionActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring.DataMonitoringActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.adapter.ArticleAdapter
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleMessageView

/**
 * 主页Fragment
 * @author  qjh
 * @date    2022-01-01
 */
class HomepageFragment : Fragment(), OnBannerListener {

    // region Attributes
    // region Views
    private lateinit var mTmv: TitleMessageView
    private lateinit var mBanner: Banner
    // basicFunction
    private lateinit var mBtnVisionCenter: LinearLayout         // 视光中心
    private lateinit var mBtnMedicinePrescription: LinearLayout // 中药配伍
    private lateinit var mBtnEyeHelpClockIn: LinearLayout       // 护眼打卡
    private lateinit var mBtnVisionStandard: LinearLayout       // 视力标准
    // selfHelpFunction
    private lateinit var mCtvSelfHelpFunction: CardTitleView
    private lateinit var mBtnDataCollection: RoundLinearLayout       // 数据采集
    private lateinit var mBtnHealthSelfAssessment: RoundLinearLayout // 健康自评
    private lateinit var mBtnDataMonitoring: RoundLinearLayout       // 数据监控
    private lateinit var mBtnOnlineBooking: RoundLinearLayout        // 在线预约
    // articles
    private lateinit var mCtvEyeHelpArticle: CardTitleView
    private lateinit var mRvArticle: RecyclerView // 文章列表
    // endregion

    private lateinit var imagePath: ArrayList<Int>      // 轮播图图片地址
    private lateinit var imageTitle: ArrayList<String>  // 轮播图图片标题
    private lateinit var adapter: ArticleAdapter
    private val articleList = ArrayList<Article>()
    // endregion

    // region Functions
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_homepage, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity() as BaseActivity
        // mTmv
        mTmv = activity.findViewById(R.id.tmv_homepage)
        mTmv.setTitle(getString(R.string.txt_homepage)) // 设置标题为“首页”

        // mBanner
        initData()
        initView()

        // mBtnVisionCenter
        mBtnVisionCenter = activity.findViewById(R.id.btn_visionCenter)
        mBtnVisionCenter.setOnClickListener {
            val intent = Intent(activity, VisionCenterActivity::class.java)
            activity.startActivity(intent) // 视光中心
        }

        // mBtnMedicinePrescription
        mBtnMedicinePrescription = activity.findViewById(R.id.btn_medicinePrescription)
        mBtnMedicinePrescription.setOnClickListener {
            val intent = Intent(activity, MedicinePrescriptionActivity::class.java)
            activity.startActivity(intent) // 中药配伍
        }

        // mBtnEyeHelpClockIn
        mBtnEyeHelpClockIn = activity.findViewById(R.id.btn_eyeHelpClockIn)
        mBtnEyeHelpClockIn.setOnClickListener {
            val intent = Intent(activity, ClockInActivity::class.java)
            activity.startActivity(intent) // 护眼打卡
        }

        // mBtnVisionStandard
        mBtnVisionStandard = activity.findViewById(R.id.btn_visionStandard)
        mBtnVisionStandard.setOnClickListener {
            val intent = Intent(activity, VisionStandardActivity::class.java)
            activity.startActivity(intent) // 视力标准
        }

        // mCtvSelfHelpFunction
        mCtvSelfHelpFunction = activity.findViewById(R.id.ctv_homepage_selfHelpFunction)
        mCtvSelfHelpFunction.setTitle(getString(R.string.txt_selfHelpFunction))

        // mBtnDataCollection
        mBtnDataCollection = activity.findViewById(R.id.btn_dataCollection)
        mBtnDataCollection.setOnClickListener {
            val intent = Intent(activity, DataCollectionActivity::class.java)
            activity.startActivity(intent) // 数据采集
        }
        // mBtnHealthSelfAssessment
        mBtnHealthSelfAssessment = activity.findViewById(R.id.btn_healthSelfAssessment)
        mBtnHealthSelfAssessment.setOnClickListener {
            val intent = Intent(activity, HealthSelfAssessmentActivity::class.java)
            activity.startActivity(intent) // 健康自评
        }

        // mBtnDataMonitoring
        mBtnDataMonitoring = activity.findViewById(R.id.btn_dataMonitoring)
        mBtnDataMonitoring.setOnClickListener {
            val intent = Intent(activity, DataMonitoringActivity::class.java)
            activity.startActivity(intent) // 数据监控
        }

        // mBtnOnlineBooking
        mBtnOnlineBooking = activity.findViewById(R.id.btn_onlineBooking)
        mBtnOnlineBooking.setOnClickListener {
            val intent = Intent(activity, AppointmentActivity::class.java)
            activity.startActivity(intent) // 在线预约
        }

        // region Article
        // mCtvEyeHelpArticle
        mCtvEyeHelpArticle = activity.findViewById(R.id.ctv_homepage_eyeHelpArticle)
        mCtvEyeHelpArticle.setTitle(getString(R.string.txt_eyeHelpArticle))
        mCtvEyeHelpArticle.showMoreBtn()
        mCtvEyeHelpArticle.setOnClickListener2MoreBtn(View.OnClickListener {
            val intent = Intent(activity, ArticleActivity::class.java)
            activity.startActivity(intent) // 点击“更多”，打开文章列表界面
        })

        // mRvArticle
        mRvArticle = activity.findViewById(R.id.rv_homepage_article)
        // 添加自定义分割线
        val divider = DividerItemDecoration(activity, DividerItemDecoration.VERTICAL)
        divider.setDrawable(
            ContextCompat.getDrawable(requireContext(), R.drawable.rv_divider_primary)!!
        )
        mRvArticle.addItemDecoration(divider)

        initArticle() // 初始化文章数据
        val layoutManager = LinearLayoutManager(activity)
        mRvArticle.layoutManager = layoutManager
        adapter = ArticleAdapter(activity, articleList)
        mRvArticle.adapter = adapter
        // endregion
    }

    // region Banner Functions
    /**
     * 初始化轮播图图片数据
     */
    private fun initData() {
        // 放图片地址的集合
        imagePath = ArrayList()
        imagePath.add(R.drawable.bg_article_text_1)
        imagePath.add(R.drawable.bg_article_text_2)
        imagePath.add(R.drawable.bg_article_text_3)

        // 放标题的集合
        imageTitle = ArrayList()
        imageTitle.add(getString(R.string.txt_articleTitle_1))
        imageTitle.add(getString(R.string.txt_articleTitle_2))
        imageTitle.add(getString(R.string.txt_articleTitle_3))
    }

    /**
     * 设置轮播图
     */
    private fun initView() {
        mBanner = requireActivity().findViewById(R.id.banner_homepage)
        mBanner.apply {
            setBannerStyle(BannerConfig.CIRCLE_INDICATOR_TITLE_INSIDE) // 设置内置样式，共有六种可以点入方法内逐一体验使用
            setImageLoader(MyImageLoader()) // 设置图片加载器，图片加载器在下方
            setImages(imagePath) // 设置图片网址或地址的集合
            setBannerAnimation(Transformer.Default) // 设置轮播的动画效果，内含多种特效，可点入方法内查找后内逐一体验
            setBannerTitles(imageTitle) // 设置轮播图的标题集合
            setDelayTime(3000) // 设置轮播间隔时间
            isAutoPlay(true) // 设置是否为自动轮播，默认为true
            setIndicatorGravity(BannerConfig.CENTER) // 设置指示器的位置（小点点），左中右
            setImages(imagePath) // 设置轮播图的图片地址集合
                .setOnBannerListener(this@HomepageFragment) // 轮播图的监听
                .start() // 必须最后调用的方法，启动轮播图
        }
    }

    /**
     * 轮播图单击事件
     */
    override fun OnBannerClick(position: Int) {
        if (context != null) {
            // 此处因为只写了文章1的xml，故只能点击第一个图片，后续可补充
            if (position == 0) {
                adapter.setArticleId(1)
                adapter.startArticleDetailsActivity()
            }
        }
    }

    /**
     * 自定义的图片加载器
     */
    inner class MyImageLoader : ImageLoader() {
        override fun displayImage(context: Context, path: Any, imageView: ImageView) {
            Glide
                .with(context)
                .load(path)
                .centerCrop()
                .into(imageView)
        } // Glide 加载图片简单用法
    }
    // endregion

    /**
     * 初始化列表中的文章数据
     */
    private fun initArticle() {
        articleList.add(
            // 因为Banner中已把前3个文章展示出来了，此处从第4个开始
            Article(
                getString(R.string.txt_articleTitle_4),
                getString(R.string.txt_articleAbstract_4),
                R.drawable.bg_article_4
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_5),
                getString(R.string.txt_articleAbstract_5),
                R.drawable.bg_article_5
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_6),
                getString(R.string.txt_articleAbstract_6),
                R.drawable.bg_article_6
            )
        )
    }
    // endregion
}