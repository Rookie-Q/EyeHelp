package com.qjh.eyehelp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.article.ArticleDetailsActivity
import com.qjh.eyehelp.bean.Article

/**
 * Article类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ArticleAdapter(
    private val activity: BaseActivity,
    private val articleList: List<Article>
) :
    RecyclerView.Adapter<ArticleAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mIvArticleImg: ImageView = view.findViewById(R.id.iv_articleImg)
        val mTvTitle: TextView = view.findViewById(R.id.tv_articleTitle)
        val mTvAbstract: TextView = view.findViewById(R.id.tv_articleAbstract)
    }

    private var mArticleId = 1 // 默认打开的文章为第1篇
    /**
     * 设置要打开的文章
     */
    fun setArticleId(articleId: Int) {
        mArticleId = articleId
    }

    fun startArticleDetailsActivity() {
        val intent = Intent(activity, ArticleDetailsActivity::class.java)
        intent.putExtra("articleId", mArticleId)
        activity.startActivity(intent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.adapterPosition
            val parentActivityName = activity.getSimpleName()
            if (position == 0) {
                // 打开第一篇文章详情
                if (parentActivityName == "BaseHomeActivity") {
                    setArticleId(4)
                } else if (parentActivityName == "ArticleActivity") {
                    setArticleId(1)
                }
                startArticleDetailsActivity()
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val article = articleList[position]
        holder.mIvArticleImg.setImageResource(article.imageId)
        holder.mTvTitle.text = article.title
        holder.mTvAbstract.text = article.abstract
    }

    override fun getItemCount() = articleList.size
}