package com.library.entity;

/**
 * 图书分类实体类，对应数据库 category 表
 */
public class Category {
    private int categoryId;      // 主键
    private String name;         // 分类名称，如：文学、计算机
    private String description;  // 分类说明

    public Category() {}

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    /** 下拉框（JComboBox）直接放 Category 对象时，显示的就是分类名 */
    @Override
    public String toString() {
        return name;
    }
}
