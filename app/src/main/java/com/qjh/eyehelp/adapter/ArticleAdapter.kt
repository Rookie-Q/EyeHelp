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
    private var articleList: List<Article> = emptyList()
) :
    RecyclerView.Adapter<ArticleAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mIvArticleImg: ImageView = view.findViewById(R.id.iv_articleImg)
        val mTvTitle: TextView = view.findViewById(R.id.tv_articleTitle)
        val mTvAbstract: TextView = view.findViewById(R.id.tv_articleAbstract)
    }

    fun submit(list: List<Article>) {
        articleList = list
        notifyDataSetChanged()
    }

    /**
     * 打开指定位置的文章详情（轮播图与列表共用）。
     */
    fun openArticle(position: Int) {
        val article = articleList.getOrNull(position) ?: return
        if (article.remoteId <= 0L) {
            return
        }
        val intent = Intent(activity, ArticleDetailsActivity::class.java)
        intent.putExtra("articleId", article.remoteId)
        intent.putExtra("articleTitle", article.title)
        activity.startActivity(intent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            openArticle(viewHolder.bindingAdapterPosition)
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
