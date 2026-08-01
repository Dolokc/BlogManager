package org.example.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.Service.ArticleService;
import org.example.Service.CategoryService;
import org.example.Service.TagService;
import org.example.dto.*;
import org.example.entity.Category;
import org.example.entity.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/back")
public class BackController {
    @Autowired
    private ArticleService articleService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private TagService tagService;

    /*
    文章相关
     */
    @GetMapping("/articles")
    public Result showAll(@RequestParam(defaultValue = "1") Integer pages,
                          @RequestParam(defaultValue = "10") Integer pageSize){
        PageResult<ArticleInfo> articleInfoPageResult = articleService.showAll(pages, pageSize);
        return Result.success(articleInfoPageResult);
    }

    @PostMapping("/create")
    public Result createArticle(@RequestBody ArticleRequest articleRequest,
                                HttpServletRequest request){
        Long userId = (Long)request.getAttribute("userId");
        Long articleId = articleService.create(articleRequest,userId);

        Map<String,Long> map = new HashMap<String, Long>();
        map.put("id",articleId);
        return Result.success(map);
    }

    @GetMapping("/articles/{id}")
    public Result showArticle(@PathVariable Long id){
        ArticleDetail articleDetail = articleService.findArticle(id);
        return Result.success(articleDetail);
    }

    @PutMapping("/articles/{id}")
    public Result updateArticle(@PathVariable Long id, @RequestBody ArticleDetail detail){
        articleService.updateArticle(id,detail);
        return Result.success();
    }

    @DeleteMapping("/articles/{id}")
    public Result LoginDeleteArticle(@PathVariable Long id){
        articleService.logiDelete(id);
        return Result.success();
    }

    @GetMapping("/recycle/articles")
    public Result showRecycleArticles(){
        List<ArticleInfo> articleInfoList = articleService.showRecycleArticles();
        return Result.success(articleInfoList);
    }

    @PutMapping("/articles/{id}/restore")
    public Result restoreArticle(@PathVariable Long id){
        articleService.restoreArticle(id);
        return Result.success();
    }

    @DeleteMapping("/articles/{id}/permanent")
    public Result deleteArticle(@PathVariable Long id){
        articleService.delete(id);
        return Result.success();
    }

    /*
    分类相关
     */
    @GetMapping("/categories")
    public Result showAllCategories(){
        List<Category> categoryList = categoryService.showAll();
        return Result.success(categoryList);
    }

    @PostMapping("/categories")
    public Result addCategory(String name,String description){
        categoryService.add(name,description);
        return Result.success();
    }

    @PutMapping("/categories/{id}")
    public Result changeCategory(@PathVariable Long id,String name,String description){
        categoryService.updateById(id,name,description);
        return Result.success();
    }

    @DeleteMapping("/categories/{id}")
    public Result deleteCategory(@PathVariable Long id){
        categoryService.deleteById(id);
        return Result.success();
    }

    /*
    标签相关
     */
    @GetMapping("/tags")
    public Result showAllTags(){
        List<Tag> tagList = tagService.showAll();
        return Result.success(tagList);
    }

    @PostMapping("/tags")
    public Result addTag(String name){
        tagService.add(name);
        return Result.success();
    }

    @PutMapping("/tags/{id}")
    public Result updateTag(@PathVariable Long id,String name){
        tagService.updateById(id,name);
        return Result.success();
    }

    @DeleteMapping("/tags/{id}")
    public Result deleteTag(@PathVariable Long id){
        tagService.deleteById(id);
        return Result.success();
    }
}
