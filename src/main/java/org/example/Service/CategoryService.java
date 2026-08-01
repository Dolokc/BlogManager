package org.example.Service;

import org.example.Mapper.ArticleMapper;
import org.example.Mapper.CategoryMapper;
import org.example.ToolClass.BusinessException;
import org.example.entity.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private ArticleMapper articleMapper;

    public List<Category> showAll() {
        return categoryMapper.findAll();
    }

    public void add(String name, String description) {
        Category category = categoryMapper.findByName(name);
        if(category != null){
            throw new BusinessException("分类已存在");
        }else{
            categoryMapper.add(name,description);
        }
    }

    public void updateById(Long id, String name, String description) {
        categoryMapper.updateById(id,name,description);
    }

    @Transactional
    public void deleteById(Long id) {
        List<Long> List = articleMapper.findByCategoryId(id);
        if(!List.isEmpty()){
            throw new BusinessException("有文章引用");
        }else {
            categoryMapper.deleteById(id);
        }
    }
}
