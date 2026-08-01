package org.example.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.example.Mapper.*;
import org.example.dto.ArticleDetail;
import org.example.dto.ArticleInfo;
import org.example.dto.ArticleRequest;
import org.example.dto.PageResult;
import org.example.entity.Article;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ArticleService {
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleTagMapper articleTagMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private UserMapper userMapper;

    @Transactional
    //创建文章
    public Long create(ArticleRequest articleRequest,Long userId){
        Article article = new Article();
        BeanUtils.copyProperties(articleRequest,article);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        article.setAuthorId(userId);
        article.setViewCount(0);
        article.setDeleted(0);

        articleMapper.insert(article);
        Long articleId = article.getId();
        for(Long tagid : articleRequest.getTagIds()){
            articleTagMapper.insert(articleId,tagid);
        }
        return articleId;
    }

    //分页展示全部文章
    public PageResult<ArticleInfo> showAll(Integer pages,Integer pageSize) {
        PageHelper.startPage(pages,pageSize);

        List<Article> articleList = articleMapper.findAll(0);
        PageInfo<Article> p = new PageInfo<>(articleList);

        List<ArticleInfo> articleInfoList = new ArrayList<>();

        for(Article article : articleList){
            ArticleInfo articleInfo = new ArticleInfo();
            articleInfo.setId(article.getId());
            articleInfo.setTitle(article.getTitle());
            articleInfo.setSummary(article.getSummary());
            articleInfo.setCoverImage(article.getCoverImage());
            articleInfo.setViewCount(article.getViewCount());
            articleInfo.setDeleted(article.getDeleted());
            articleInfo.setCategoryId(article.getCategoryId());
            articleInfo.setAuthorName(userMapper.getNameById(article.getAuthorId()));
            articleInfo.setAuthorId(article.getAuthorId());
            articleInfo.setCategoryName(categoryMapper.getNameById(article.getCategoryId()));
            articleInfo.setCreateTime(article.getCreateTime());
            articleInfo.setUpdateTime(article.getUpdateTime());
            articleInfo.setTags(tagMapper.findAllByArticleId(article.getId()));
            articleInfoList.add(articleInfo);
        }

        return new PageResult<>(p.getTotal(),articleInfoList);
    }

    //展示文章
    public ArticleDetail findArticle(Long id){
        ArticleDetail articleDetail = articleMapper.findById(id);
        if (articleDetail == null) {
            return null;
        }
        articleDetail.setTags(tagMapper.findAllByArticleId(id));
        return articleDetail;
    }

    //更新文章
    public void updateArticle(Long id, ArticleDetail detail) {
        articleMapper.update(id,detail);
    }

    //逻辑删除文章
    public void logiDelete(Long id) {
        articleMapper.changeExist(1,id);
    }

    //展示回收站文章
    public List<ArticleInfo> showRecycleArticles() {
        List<Article> articleList = articleMapper.findAll(1);
        List<ArticleInfo> articleInfoList = new ArrayList<>();

        for(Article article : articleList){
            ArticleInfo articleInfo = new ArticleInfo();
            articleInfo.setId(article.getId());
            articleInfo.setTitle(article.getTitle());
            articleInfo.setSummary(article.getSummary());
            articleInfo.setCoverImage(article.getCoverImage());
            articleInfo.setViewCount(article.getViewCount());
            articleInfo.setDeleted(article.getDeleted());
            articleInfo.setCategoryId(article.getCategoryId());
            articleInfo.setAuthorName(userMapper.getNameById(article.getAuthorId()));
            articleInfo.setAuthorId(article.getAuthorId());
            articleInfo.setCategoryName(categoryMapper.getNameById(article.getCategoryId()));
            articleInfo.setCreateTime(article.getCreateTime());
            articleInfo.setUpdateTime(article.getUpdateTime());
            articleInfo.setTags(tagMapper.findAllByArticleId(article.getId()));
            articleInfoList.add(articleInfo);
        }

        return articleInfoList;
    }

    //恢复文章
    public void restoreArticle(Long id) {
        articleMapper.changeExist(0,id);
    }

    //永久删除
    @Transactional
    public void delete(Long id) {
        articleTagMapper.deleteByArticleId(id);
        articleMapper.delete(id);
    }
}
