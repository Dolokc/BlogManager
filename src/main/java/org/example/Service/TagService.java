package org.example.Service;

import org.example.Mapper.ArticleMapper;
import org.example.Mapper.ArticleTagMapper;
import org.example.Mapper.TagMapper;
import org.example.ToolClass.BusinessException;
import org.example.entity.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleTagMapper articleTagMapper;

    public List<Tag> showAll() {
        return tagMapper.findAll();
    }

    public void add(String name) {
        Tag tag = tagMapper.findByName(name);
        if(tag != null){
            throw new BusinessException("标签已存在");
        }else{
            tagMapper.add(name);
        }
    }

    public void updateById(Long id, String name) {
        tagMapper.updateById(id,name);
    }

    @Transactional
    public void deleteById(Long id) {
        List<Long> List = articleTagMapper.findByTagId(id);
        if(!List.isEmpty()){
            throw new BusinessException("有文章引用");
        }else {
            tagMapper.deleteById(id);
        }
    }
}
